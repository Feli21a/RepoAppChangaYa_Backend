package com.changaya.changaya_backend.servicios;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.TipoMensaje;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.ConfirmacionChanga;
import com.changaya.changaya_backend.modelos.Mensaje;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChatRepositorio;
import com.changaya.changaya_backend.repositorios.ConfirmacionChangaRepositorio;
import com.changaya.changaya_backend.repositorios.MensajeRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ConfirmacionChangaServicio {

    private final ConfirmacionChangaRepositorio confirmacionRepo;
    private final ChangaRepositorio changaRepo;
    private final ChatRepositorio chatRepo;
    private final UsuarioRepositorio usuarioRepo;
    private final MensajeRepositorio mensajeRepo;
    private final SimpMessagingTemplate messagingTemplate;

    // Eventos del ciclo de vida (paquete eventos/).
    @Autowired
    private ApplicationEventPublisher eventos;

    public ConfirmacionChangaServicio(
            ConfirmacionChangaRepositorio confirmacionRepo,
            ChangaRepositorio changaRepo,
            ChatRepositorio chatRepo,
            UsuarioRepositorio usuarioRepo,
            MensajeRepositorio mensajeRepo,
            SimpMessagingTemplate messagingTemplate) {
        this.confirmacionRepo = confirmacionRepo;
        this.changaRepo = changaRepo;
        this.chatRepo = chatRepo;
        this.usuarioRepo = usuarioRepo;
        this.mensajeRepo = mensajeRepo;
        this.messagingTemplate = messagingTemplate;
    }

    
    @Transactional
    public void procesarConfirmacion(Long idChat, Long idRemitente, boolean acepta) {
        Chat chat = chatRepo.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));
        Changa changa = chat.getChanga();

        if (changa == null) {
            throw new RuntimeException("El chat no tiene una changa asociada");
        }

        Usuario usuario = usuarioRepo.findById(idRemitente)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));


        //Buscar o crear confirmación (sin nulls)
        ConfirmacionChanga confirmacion = confirmacionRepo.findByChat_IdChat(idChat)
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    ConfirmacionChanga nueva = new ConfirmacionChanga(changa, chat);
                    nueva = confirmacionRepo.saveAndFlush(nueva);
                    return nueva;
                });

        //Si ya está cancelada o completada, solo reenviar evento
        if (confirmacion.isCancelada() || confirmacion.isCompletada()) {
            enviarEventoConfirmacion(chat, confirmacion);
            return;
        }

        //Si rechaza la confirmación
        if (!acepta) {
            confirmacion.setCancelada(true);
            confirmacionRepo.saveAndFlush(confirmacion);

            guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");
            enviarEventoConfirmacion(chat, confirmacion);
            return;
        }

        
        if (usuario.getIdUsuario().equals(changa.getUsuario().getIdUsuario())) {
            confirmacion.setClienteConfirmo(true);
        } else if (changa.getChangueroAsignado() != null
                && usuario.getIdUsuario().equals(changa.getChangueroAsignado().getIdUsuario())) {
            confirmacion.setChangueroConfirmo(true);
        } else {
            throw new RuntimeException("Usuario no pertenece a esta changa");
        }

        confirmacionRepo.saveAndFlush(confirmacion);

        //Si ambos confirmaron, marca como completada
        if (confirmacion.isClienteConfirmo() && confirmacion.isChangueroConfirmo()) {
            EstadoChanga anterior = changa.getEstado();
            changa.setEstado(EstadoChanga.EN_CURSO);
            changaRepo.saveAndFlush(changa);
            eventos.publishEvent(new ChangaEstadoCambiadoEvent(
                    changa.getIdChanga(), anterior, EstadoChanga.EN_CURSO));
            confirmacion.setCompletada(true);
            confirmacionRepo.saveAndFlush(confirmacion);
        }

       
        guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");
        enviarEventoConfirmacion(chat, confirmacion);
    }

    private void guardarMensajeConfirmacion(Chat chat, Usuario usuario, String contenido) {
        Mensaje mensaje = new Mensaje();
        mensaje.setChat(chat);
        mensaje.setRemitente(usuario);
        mensaje.setContenido(contenido);
        mensaje.setTipoMensaje(TipoMensaje.CONFIRMACION_CHANGA);
        mensaje.setFechaEnvio(java.time.LocalDateTime.now());
        mensaje.setLeido(false);
        mensajeRepo.saveAndFlush(mensaje);

    }

    //evento WebSocket a /topic/chat/{id}
    private void enviarEventoConfirmacion(Chat chat, ConfirmacionChanga c) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "confirmacion");
        payload.put("idChat", chat.getIdChat());
        payload.put("clienteConfirmo", c.isClienteConfirmo());
        payload.put("changueroConfirmo", c.isChangueroConfirmo());
        payload.put("cancelada", c.isCancelada());
        payload.put("completada", c.isCompletada());

        messagingTemplate.convertAndSend("/topic/chat/" + chat.getIdChat(), payload);
    }

    @Transactional
    public void cancelarConfirmacion(Long idChat, Long idUsuario) {
        Chat chat = chatRepo.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        ConfirmacionChanga confirmacion = confirmacionRepo
                .findTopByChat_IdChatOrderByFechaCreacionDesc(idChat)
                .orElseThrow(() -> new RuntimeException("No hay confirmación activa para este chat"));

        if (confirmacion.isCompletada()) {
            throw new RuntimeException("No se puede cancelar una confirmación completada");
        }

        confirmacion.setCancelada(true);
        confirmacionRepo.saveAndFlush(confirmacion);

        Usuario usuario = usuarioRepo.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");

       
        Changa changa = chat.getChanga();
        if (changa != null) {
            EstadoChanga anterior = changa.getEstado();
            changa.setEstado(EstadoChanga.ACTIVA);
            changa.setChangueroAsignado(null);
            changaRepo.saveAndFlush(changa);
            eventos.publishEvent(new ChangaEstadoCambiadoEvent(
                    changa.getIdChanga(), anterior, EstadoChanga.ACTIVA));
        }

        
        List<ConfirmacionChanga> confirmaciones = confirmacionRepo.findByChat_IdChat(idChat);
        if (!confirmaciones.isEmpty()) {
            confirmacionRepo.deleteAll(confirmaciones);
        }

        // Borrar mensajes del chat
        List<Mensaje> mensajes = mensajeRepo.findByChat_IdChat(idChat);
        if (!mensajes.isEmpty()) {
            mensajeRepo.deleteAll(mensajes);
        }

        
        chatRepo.delete(chat);
        chatRepo.flush();

        
        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "confirmacion");
        payload.put("idChat", idChat);
        payload.put("cancelada", true);
        payload.put("mensaje", "La changa fue cancelada y el chat eliminado.");
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, payload);

    }
}

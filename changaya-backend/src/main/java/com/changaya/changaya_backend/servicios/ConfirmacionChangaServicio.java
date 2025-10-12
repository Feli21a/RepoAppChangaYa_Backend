package com.changaya.changaya_backend.servicios;

import java.util.HashMap;
import java.util.Map;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.enums.TipoMensaje;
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

        System.out.println("💾 Procesando ConfirmacionChanga: changa=" + changa.getIdChanga() + " | chat=" + chat.getIdChat());

        // Buscar o crear confirmación
        ConfirmacionChanga confirmacion = confirmacionRepo.findByChat_IdChat(idChat).orElse(null);
        if (confirmacion == null) {
            confirmacion = new ConfirmacionChanga(changa, chat);
            confirmacion = confirmacionRepo.saveAndFlush(confirmacion);
            System.out.println("✅ Nueva ConfirmacionChanga guardada con ID: " + confirmacion.getIdConfirmacion());
        }

        // Si ya está cerrada
        if (confirmacion.isCancelada() || confirmacion.isCompletada()) {
            enviarEventoConfirmacion(chat, confirmacion);
            return;
        }

        // Si rechaza
        if (!acepta) {
            confirmacion.setCancelada(true);
            confirmacionRepo.saveAndFlush(confirmacion);

            // 🔹 Guardar mensaje de confirmación cancelada
            guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");

            enviarEventoConfirmacion(chat, confirmacion);
            return;
        }

        // Registrar confirmaciones
        if (usuario.getIdUsuario().equals(changa.getUsuario().getIdUsuario())) {
            confirmacion.setClienteConfirmo(true);
        } else if (changa.getChangueroAsignado() != null
                && usuario.getIdUsuario().equals(changa.getChangueroAsignado().getIdUsuario())) {
            confirmacion.setChangueroConfirmo(true);
        } else {
            throw new RuntimeException("Usuario no pertenece a esta changa");
        }

        confirmacionRepo.saveAndFlush(confirmacion);

        // Si ambos confirman
        if (confirmacion.isClienteConfirmo() && confirmacion.isChangueroConfirmo()) {
            changa.setEstado("EN CURSO");
            changaRepo.saveAndFlush(changa);
            confirmacion.setCompletada(true);
            confirmacionRepo.saveAndFlush(confirmacion);
        }

        // 🔹 Guardar el mensaje persistente de confirmación
        guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");

        // Emitir evento WebSocket
        enviarEventoConfirmacion(chat, confirmacion);
    }

    /**
     * Crea un mensaje persistente de tipo CONFIRMACION_CHANGA en la base de
     * datos.
     */
    private void guardarMensajeConfirmacion(Chat chat, Usuario usuario, String contenido) {
        Mensaje mensaje = new Mensaje();
        mensaje.setChat(chat);
        mensaje.setRemitente(usuario);
        mensaje.setContenido(contenido);
        mensaje.setTipoMensaje(TipoMensaje.CONFIRMACION_CHANGA);
        mensaje.setFechaEnvio(java.time.LocalDateTime.now());
        mensaje.setLeido(false);
        mensajeRepo.saveAndFlush(mensaje);

        System.out.println("💬 Mensaje CONFIRMACION_CHANGA guardado en DB (chat " + chat.getIdChat() + ")");
    }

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

        ConfirmacionChanga confirmacion = confirmacionRepo.findByChat_IdChat(idChat)
                .orElseThrow(() -> new RuntimeException("No hay confirmación activa"));

        if (confirmacion.isCompletada()) {
            throw new RuntimeException("No se puede cancelar una confirmación completada");
        }

        confirmacion.setCancelada(true);
        confirmacionRepo.saveAndFlush(confirmacion);

        // Guardar mensaje de cancelación
        Usuario usuario = usuarioRepo.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");

        enviarEventoConfirmacion(chat, confirmacion);
    }
}

package com.changaya.changaya_backend.servicios;

import java.util.HashMap;
import java.util.List;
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

    // 🔹 Procesa la confirmación de inicio de changa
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

        // ✅ Buscar o crear confirmación (sin nulls)
        ConfirmacionChanga confirmacion = confirmacionRepo.findByChat_IdChat(idChat)
                .stream()
                .findFirst()
                .orElseGet(() -> {
                    ConfirmacionChanga nueva = new ConfirmacionChanga(changa, chat);
                    nueva = confirmacionRepo.saveAndFlush(nueva);
                    System.out.println("✅ Nueva ConfirmacionChanga guardada con ID: " + nueva.getIdConfirmacion());
                    return nueva;
                });

        // 🚫 Si ya está cancelada o completada, solo reenviar evento
        if (confirmacion.isCancelada() || confirmacion.isCompletada()) {
            enviarEventoConfirmacion(chat, confirmacion);
            return;
        }

        // ❌ Si rechaza la confirmación
        if (!acepta) {
            confirmacion.setCancelada(true);
            confirmacionRepo.saveAndFlush(confirmacion);

            guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");
            enviarEventoConfirmacion(chat, confirmacion);
            return;
        }

        // 🧩 Registrar la confirmación según el tipo de usuario
        if (usuario.getIdUsuario().equals(changa.getUsuario().getIdUsuario())) {
            confirmacion.setClienteConfirmo(true);
        } else if (changa.getChangueroAsignado() != null
                && usuario.getIdUsuario().equals(changa.getChangueroAsignado().getIdUsuario())) {
            confirmacion.setChangueroConfirmo(true);
        } else {
            throw new RuntimeException("Usuario no pertenece a esta changa");
        }

        confirmacionRepo.saveAndFlush(confirmacion);

        // 🚀 Si ambos confirmaron, marcar como completada
        if (confirmacion.isClienteConfirmo() && confirmacion.isChangueroConfirmo()) {
            changa.setEstado("EN CURSO");
            changaRepo.saveAndFlush(changa);
            confirmacion.setCompletada(true);
            confirmacionRepo.saveAndFlush(confirmacion);
        }

        // 💬 Guardar mensaje persistente
        guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");

        // 📡 Enviar evento WebSocket a ambos usuarios
        enviarEventoConfirmacion(chat, confirmacion);
    }

    // 🔹 Crea mensaje de tipo CONFIRMACION_CHANGA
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

    // 🔹 Envía evento WebSocket a /topic/chat/{id}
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

    // 🔹 Cancela confirmación y elimina todo el chat (en orden correcto)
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

        // 1️⃣ Marcar confirmación como cancelada
        confirmacion.setCancelada(true);
        confirmacionRepo.saveAndFlush(confirmacion);

        Usuario usuario = usuarioRepo.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        guardarMensajeConfirmacion(chat, usuario, "__CONFIRMAR_CHANGA__");

        // 2️⃣ Reactivar changa
        Changa changa = chat.getChanga();
        if (changa != null) {
            changa.setEstado("ACTIVA");
            changa.setChangueroAsignado(null);
            changaRepo.saveAndFlush(changa);
        }

        // 3️⃣ Borrar confirmaciones asociadas
        List<ConfirmacionChanga> confirmaciones = confirmacionRepo.findByChat_IdChat(idChat);
        if (!confirmaciones.isEmpty()) {
            confirmacionRepo.deleteAll(confirmaciones);
        }

        // 4️⃣ Borrar mensajes del chat
        List<Mensaje> mensajes = mensajeRepo.findByChat_IdChat(idChat);
        if (!mensajes.isEmpty()) {
            mensajeRepo.deleteAll(mensajes);
        }

        // 5️⃣ Borrar el chat
        chatRepo.delete(chat);
        chatRepo.flush();

        // 6️⃣ Emitir evento WS
        Map<String, Object> payload = new HashMap<>();
        payload.put("tipo", "confirmacion");
        payload.put("idChat", idChat);
        payload.put("cancelada", true);
        payload.put("mensaje", "La changa fue cancelada y el chat eliminado.");
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, payload);

        System.out.println("❌ Confirmación cancelada: chat eliminado y changa reactivada.");
    }
}

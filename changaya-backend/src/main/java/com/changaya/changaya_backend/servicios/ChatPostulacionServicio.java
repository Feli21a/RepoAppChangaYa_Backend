package com.changaya.changaya_backend.servicios;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.enums.TipoMensaje;
import com.changaya.changaya_backend.modelos.ChatPostulacion;
import com.changaya.changaya_backend.modelos.Mensaje;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChatPostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.MensajeRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ChatPostulacionServicio {

    private final ChatPostulacionRepositorio chatPostulacionRepositorio;
    private final MensajeRepositorio mensajeRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final SimpMessagingTemplate messagingTemplate;

    public ChatPostulacionServicio(
            ChatPostulacionRepositorio chatPostulacionRepositorio,
            MensajeRepositorio mensajeRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            SimpMessagingTemplate messagingTemplate) {
        this.chatPostulacionRepositorio = chatPostulacionRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.messagingTemplate = messagingTemplate;
    }

    /* ============================================================
       🧩 CREAR CHAT DE POSTULACIÓN SI NO EXISTE
     ============================================================ */
    @Transactional
    public ChatPostulacion crearChatPostulacionSiNoExiste(Postulacion postulacion) {
        return chatPostulacionRepositorio.findByPostulacion(postulacion)
                .orElseGet(() -> chatPostulacionRepositorio.save(new ChatPostulacion(postulacion)));
    }

    /* ============================================================
       💬 ENVIAR MENSAJE (WebSocket)
     ============================================================ */
    @Transactional
    public MensajeDTO enviarMensajeWebSocket(Long idChatPostulacion, Long idRemitente, String contenido) {
        ChatPostulacion chatPostulacion = chatPostulacionRepositorio.findById(idChatPostulacion)
                .orElseThrow(() -> new RuntimeException("Chat de postulación no encontrado"));

        if (!chatPostulacion.getActivo()) {
            throw new RuntimeException("El chat de postulación está cerrado.");
        }

        Usuario remitente = usuarioRepositorio.findById(idRemitente)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Mensaje mensaje = new Mensaje(chatPostulacion, remitente, contenido, "ENTREGADO");
        mensaje.setTipoMensaje(TipoMensaje.MENSAJE);

        Mensaje guardado = mensajeRepositorio.save(mensaje);

        MensajeDTO dto = new MensajeDTO(
                guardado.getIdMensaje(),
                guardado.getRemitente().getIdUsuario(),
                guardado.getContenido(),
                guardado.getFechaEnvio(),
                guardado.getLeido(),
                "POSTULACION",
                guardado.getEstadoEntrega(),
                guardado.getTipoMensaje().name()
        );

        // 📡 Notificar a canal de WebSocket específico
        messagingTemplate.convertAndSend("/topic/chatPostulacion/" + idChatPostulacion, dto);

        return dto;
    }

    /* ============================================================
       📜 OBTENER MENSAJES
     ============================================================ */
    public List<MensajeDTO> obtenerMensajes(Long idChatPostulacion) {
        return mensajeRepositorio.findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(idChatPostulacion)
                .stream()
                .map(m -> new MensajeDTO(
                m.getIdMensaje(),
                m.getRemitente().getIdUsuario(),
                m.getContenido(),
                m.getFechaEnvio(),
                m.getLeido(),
                "POSTULACION",
                m.getEstadoEntrega(),
                m.getTipoMensaje() != null ? m.getTipoMensaje().name() : TipoMensaje.MENSAJE.name()
        ))
                .collect(Collectors.toList());
    }

    /* ============================================================
       🗑️ ELIMINAR CHATS AL ASIGNAR CHANGUERO
     ============================================================ */
    @Transactional
    public void eliminarChatsDePostulaciones(Long idChanga) {
        // Buscar todos los chats de postulaciones relacionadas a la changa tradicional
        List<ChatPostulacion> chats = chatPostulacionRepositorio.findAll().stream()
                .filter(c -> c.getPostulacion().getChangaTradicional().getIdChangaTradicional().equals(idChanga))
                .collect(Collectors.toList());

        chats.forEach(c -> {
            mensajeRepositorio.deleteAll(
                    mensajeRepositorio.findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(c.getIdChatPostulacion())
            );
            chatPostulacionRepositorio.delete(c);
        });
    }

}

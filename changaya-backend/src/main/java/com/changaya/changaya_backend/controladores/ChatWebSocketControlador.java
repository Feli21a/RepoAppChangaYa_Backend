package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.DTOs.MensajeLeidoDTO;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.servicios.ChatServicio;

@Controller
public class ChatWebSocketControlador {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatServicio chatServicio;

    // Endpoint WebSocket: /app/chat/{idChat}/send
    @MessageMapping("/chat/{idChat}/send")
    public void recibirMensaje(@DestinationVariable Long idChat, @Payload EnviarMensajeRequest request) {
        MensajeDTO mensajeGuardado = chatServicio.enviarMensajeWebSocket(idChat, request.getIdRemitente(), request.getContenido());

        // Publicar a todos los suscriptores del chat
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, mensajeGuardado);
    }

    // 👁️‍🗨️ Marcar mensajes como leídos
    @MessageMapping("/chat/{idChat}/leidos")
    public void marcarMensajesLeidos(@DestinationVariable Long idChat, @Payload MensajeLeidoDTO request) {
        System.out.println("👁️‍🗨️ WS recibido: marcar leídos chat " + idChat + " usuario " + request.getIdUsuario());

        // 📦 Actualizar mensajes en BD y obtener los IDs de los mensajes que cambiaron
        List<Long> idsLeidos = chatServicio.marcarMensajesComoLeidos(idChat, request.getIdUsuario());

        if (idsLeidos.isEmpty()) {
            System.out.println("ℹ️ No hay mensajes para marcar como leídos");
            return;
        }

        // 📤 Notificar a ambos usuarios
        Chat chat = chatServicio.obtenerChat(idChat);
        Long idOtro = chat.getCliente().getIdUsuario().equals(request.getIdUsuario())
                ? chat.getChanguero().getIdUsuario()
                : chat.getCliente().getIdUsuario();

        MensajeLeidoDTO dto = new MensajeLeidoDTO(idChat, request.getIdUsuario());
        dto.setIdsLeidos(idsLeidos);

        // 🔄 Notificar al receptor (actual chat abierto)
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, dto);

        // 🔔 Notificar al otro usuario (para actualizar lista de chats)
        messagingTemplate.convertAndSend("/topic/chats/" + idOtro, dto);

        System.out.println("✅ Mensajes marcados como leídos: " + idsLeidos.size() + " notificado a usuario " + idOtro);
    }

}

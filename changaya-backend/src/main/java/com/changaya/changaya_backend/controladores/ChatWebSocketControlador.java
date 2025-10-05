package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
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
}

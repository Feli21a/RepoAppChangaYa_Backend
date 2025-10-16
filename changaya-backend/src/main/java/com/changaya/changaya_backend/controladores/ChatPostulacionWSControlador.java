package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.changaya.changaya_backend.DTOs.ChatPostulacionResumenDTO;
import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.modelos.ChatPostulacion;
import com.changaya.changaya_backend.servicios.ChatPostulacionServicio;

@Controller
public class ChatPostulacionWSControlador {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatPostulacionServicio chatPostulacionServicio;

    // 📨 Enviar mensaje a un chat temporal
    @MessageMapping("/chatPostulacion/{idChatPostulacion}/send")
    public void enviarMensaje(@DestinationVariable Long idChatPostulacion, @Payload EnviarMensajeRequest request) {
        MensajeDTO mensaje = chatPostulacionServicio.enviarMensajeWebSocket(
                idChatPostulacion,
                request.getIdRemitente(),
                request.getContenido()
        );

        messagingTemplate.convertAndSend("/topic/chatPostulacion/" + idChatPostulacion, mensaje);

        ChatPostulacion chat = chatPostulacionServicio.obtenerChatPostulacion(idChatPostulacion);
        ChatPostulacionResumenDTO resumen = chatPostulacionServicio
                .construirResumen(idChatPostulacion, request.getIdRemitente()); // 👈 pasa el remitente

        Long idCliente = chat.getPostulacion().getChangaTradicional().getChanga().getUsuario().getIdUsuario();
        Long idChanguero = chat.getPostulacion().getUsuario().getIdUsuario();

        messagingTemplate.convertAndSend("/topic/chatPostulacion/resumen/" + idCliente, resumen);
        messagingTemplate.convertAndSend("/topic/chatPostulacion/resumen/" + idChanguero, resumen);
    }

}

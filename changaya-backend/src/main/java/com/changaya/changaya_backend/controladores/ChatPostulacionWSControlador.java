package com.changaya.changaya_backend.controladores;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.changaya.changaya_backend.DTOs.ChatPostulacionResumenDTO;
import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.DTOs.MensajeLeidoDTO;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.ChatPostulacion;
import com.changaya.changaya_backend.servicios.ChatPostulacionServicio;

@Controller
public class ChatPostulacionWSControlador {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatPostulacionServicio chatPostulacionServicio;

    //Enviar mensaje a un chat temporal
    @MessageMapping("/chatPostulacion/{idChatPostulacion}/send")
    public void enviarMensaje(@DestinationVariable Long idChatPostulacion, @Payload EnviarMensajeRequest request) {
        MensajeDTO mensaje;
        try {
            mensaje = chatPostulacionServicio.enviarMensajeWebSocket(
                    idChatPostulacion,
                    request.getIdRemitente(),
                    request.getContenido()
            );
        } catch (ReglaNegocioException e) {
            // Por WebSocket no hay respuesta HTTP: el motivo va solo a quien
            // escribió (RF21, entre otros), para que la app lo muestre.
            messagingTemplate.convertAndSend("/topic/errores/" + request.getIdRemitente(),
                    Map.of("mensaje", e.getMessage()));
            return;
        }

        messagingTemplate.convertAndSend("/topic/chatPostulacion/" + idChatPostulacion, mensaje);

        ChatPostulacion chat = chatPostulacionServicio.obtenerChatPostulacion(idChatPostulacion);
        ChatPostulacionResumenDTO resumen = chatPostulacionServicio
                .construirResumen(idChatPostulacion, request.getIdRemitente()); // 👈 pasa el remitente

        Long idCliente = chat.getPostulacion().getChangaTradicional().getChanga().getUsuario().getIdUsuario();
        Long idChanguero = chat.getPostulacion().getUsuario().getIdUsuario();

        messagingTemplate.convertAndSend("/topic/chatPostulacion/resumen/" + idCliente, resumen);
        messagingTemplate.convertAndSend("/topic/chatPostulacion/resumen/" + idChanguero, resumen);
    }

    @MessageMapping("/chatPostulacion/{idChatPostulacion}/leidos")
    public void marcarMensajesLeidos(@DestinationVariable Long idChatPostulacion, @Payload MensajeLeidoDTO request) {

        List<Long> idsLeidos = chatPostulacionServicio.marcarMensajesComoLeidos(idChatPostulacion, request.getIdUsuario());


        //Crear DTO para enviar al frontend
        MensajeLeidoDTO dto = new MensajeLeidoDTO(
                idChatPostulacion,
                request.getIdUsuario(),
                idsLeidos
        );

        //Notificar a los dos usuarios del chat de postulación
        ChatPostulacion chat = chatPostulacionServicio.obtenerChatPostulacion(idChatPostulacion);

        Long idCliente = chat.getPostulacion().getChangaTradicional().getChanga().getUsuario().getIdUsuario();
        Long idChanguero = chat.getPostulacion().getUsuario().getIdUsuario();

        messagingTemplate.convertAndSend("/topic/chatPostulacion/" + idChatPostulacion, dto);
        messagingTemplate.convertAndSend("/topic/chatPostulacion/resumen/" + idCliente, dto);
        messagingTemplate.convertAndSend("/topic/chatPostulacion/resumen/" + idChanguero, dto);

    }

}

package com.changaya.changaya_backend.controladores;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.DTOs.MensajeLeidoDTO;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.servicios.ChatServicio;

@Controller
public class ChatWebSocketControlador {

    @Autowired
    private SimpMessagingTemplate messagingTemplate;

    @Autowired
    private ChatServicio chatServicio;

    // Endpoint WebSocket
    @MessageMapping("/chat/{idChat}/send")
    public void recibirMensaje(@DestinationVariable Long idChat, @Payload EnviarMensajeRequest request) {
        MensajeDTO mensajeGuardado;
        try {
            mensajeGuardado = chatServicio.enviarMensajeWebSocket(idChat, request.getIdRemitente(), request.getContenido());
        } catch (ReglaNegocioException e) {
            // Por WebSocket no hay respuesta HTTP: el motivo va solo a quien
            // escribió (RF21, entre otros), para que la app lo muestre.
            messagingTemplate.convertAndSend("/topic/errores/" + request.getIdRemitente(),
                    Map.of("mensaje", e.getMessage()));
            return;
        }

        //Publicar a todos los suscriptores del chat
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, mensajeGuardado);
    }

    //Marcar mensajes como leidos
    @MessageMapping("/chat/{idChat}/leidos")
    public void marcarMensajesLeidos(@DestinationVariable Long idChat, @Payload MensajeLeidoDTO request) {
        

        //Actualizar mensajes en BD y obtener los IDs de los mensajes que cambiaron
        List<Long> idsLeidos = chatServicio.marcarMensajesComoLeidos(idChat, request.getIdUsuario());

        //Notificar a ambos usuarios
        Chat chat = chatServicio.obtenerChat(idChat);
        Long idOtro = chat.getCliente().getIdUsuario().equals(request.getIdUsuario())
                ? chat.getChanguero().getIdUsuario()
                : chat.getCliente().getIdUsuario();

        MensajeLeidoDTO dto = new MensajeLeidoDTO(idChat, request.getIdUsuario());
        dto.setIdsLeidos(idsLeidos);

        //Notificar al receptor (actual chat abierto)
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, dto);

        //Notificar al otro usuario (para actualizar lista de chats)
        messagingTemplate.convertAndSend("/topic/chats/" + idOtro, dto);

    }

}

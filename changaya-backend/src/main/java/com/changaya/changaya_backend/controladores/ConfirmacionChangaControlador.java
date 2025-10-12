package com.changaya.changaya_backend.controladores;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import com.changaya.changaya_backend.DTOs.ConfirmacionRequest;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.ConfirmacionChanga;
import com.changaya.changaya_backend.repositorios.ChatRepositorio;
import com.changaya.changaya_backend.repositorios.ConfirmacionChangaRepositorio;
import com.changaya.changaya_backend.servicios.ConfirmacionChangaServicio;

/**
 * Controlador WebSocket y REST para manejar la confirmación de changas.
 *
 * - WebSocket: /app/chats/{idChat}/confirmacion - REST:
 * /api/chats/{idChat}/confirmacion
 */
@Controller
@RequestMapping("/api/chats")
public class ConfirmacionChangaControlador {

    private final ConfirmacionChangaServicio confirmacionServicio;
    private final ChatRepositorio chatRepo;
    private final ConfirmacionChangaRepositorio confirmacionRepo;

    public ConfirmacionChangaControlador(
            ConfirmacionChangaServicio confirmacionServicio,
            ChatRepositorio chatRepo,
            ConfirmacionChangaRepositorio confirmacionRepo) {
        this.confirmacionServicio = confirmacionServicio;
        this.chatRepo = chatRepo;
        this.confirmacionRepo = confirmacionRepo;
    }

    /**
     * 🔹 Endpoint REST para obtener el estado actual de la confirmación. Se
     * utiliza al abrir el chat para mostrar el estado persistido.
     */
    @GetMapping("/{idChat}/confirmacion")
    public ResponseEntity<Map<String, Object>> obtenerEstadoConfirmacion(@PathVariable Long idChat) {
        Chat chat = chatRepo.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        ConfirmacionChanga confirmacion = confirmacionRepo
                .findByChat_IdChat(chat.getIdChat())
                .stream()
                .findFirst()
                .orElse(null);

        Map<String, Object> data = new HashMap<>();
        data.put("existe", confirmacion != null);

        if (confirmacion != null) {
            data.put("clienteConfirmo", confirmacion.isClienteConfirmo());
            data.put("changueroConfirmo", confirmacion.isChangueroConfirmo());
            data.put("cancelada", confirmacion.isCancelada());
            data.put("completada", confirmacion.isCompletada());
        }

        return ResponseEntity.ok(data);
    }

    @PutMapping("/{idChat}/confirmacion/cancelar/{idUsuario}")
    public ResponseEntity<?> cancelarConfirmacion(
            @PathVariable Long idChat,
            @PathVariable Long idUsuario) {

        confirmacionServicio.cancelarConfirmacion(idChat, idUsuario);
        return ResponseEntity.ok().build();
    }

    /**
     * 🔹 Endpoint WebSocket (STOMP) Flutter enviará mensajes a
     * /app/chats/{idChat}/confirmacion
     *
     * Ejemplo del payload esperado: { "idRemitente": 5, "acepta": true }
     */
    @MessageMapping("/chats/{idChat}/confirmacion")
    public void confirmarChanga(
            @DestinationVariable Long idChat,
            @Payload ConfirmacionRequest payload) {

        confirmacionServicio.procesarConfirmacion(
                idChat,
                payload.getIdRemitente(),
                payload.isAcepta());
    }
}

package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.ChatResumenDTO;
import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.servicios.ChatServicio;

@RestController
@RequestMapping("/api/chats")
@CrossOrigin(origins = "*")
public class ChatControlador {

    private final ChatServicio chatServicio;
    private final UsuarioRepositorio usuarioRepositorio;

    public ChatControlador(ChatServicio chatServicio, UsuarioRepositorio usuarioRepositorio) {
        this.chatServicio = chatServicio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    @GetMapping("/{idChat}/mensajes")
    public ResponseEntity<List<MensajeDTO>> obtenerMensajes(@PathVariable Long idChat) {
        return ResponseEntity.ok(chatServicio.obtenerMensajes(idChat));
    }

    @PostMapping("/{idChat}/mensajes")
    public ResponseEntity<MensajeDTO> enviarMensaje(@PathVariable Long idChat, @RequestBody EnviarMensajeRequest request) {
        Usuario remitente = usuarioRepositorio.findById(request.getIdRemitente())
                .orElseThrow(() -> new RuntimeException("Remitente no encontrado"));

        return ResponseEntity.ok(chatServicio.enviarMensaje(idChat, remitente, request));
    }

    @GetMapping("/{idUsuario}")
    public ResponseEntity<List<ChatResumenDTO>> listarChatsPorUsuario(@PathVariable Long idUsuario) {
        List<ChatResumenDTO> chats = chatServicio.listarChatsPorUsuario(idUsuario);
        return ResponseEntity.ok(chats);
    }

    @GetMapping("/changa/{idChanga}")
    public ResponseEntity<ChatResumenDTO> obtenerChatPorChanga(@PathVariable Long idChanga) {
        ChatResumenDTO chat = chatServicio.obtenerChatPorChanga(idChanga);
        return ResponseEntity.ok(chat);
    }

    @DeleteMapping("/{idChat}")
    public ResponseEntity<Void> eliminarChat(@PathVariable Long idChat) {
        chatServicio.eliminarChat(idChat);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    @PutMapping("/{idChat}/leidos/{idUsuario}")
    public ResponseEntity<Void> marcarLeidos(
            @PathVariable Long idChat,
            @PathVariable Long idUsuario) {
        try {
            chatServicio.marcarMensajesComoLeidos(idChat, idUsuario);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

}

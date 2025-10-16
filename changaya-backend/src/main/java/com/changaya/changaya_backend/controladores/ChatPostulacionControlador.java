package com.changaya.changaya_backend.controladores;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.modelos.ChatPostulacion;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.repositorios.PostulacionRepositorio;
import com.changaya.changaya_backend.servicios.ChatPostulacionServicio;

@RestController
@RequestMapping("/api/chatPostulacion")
public class ChatPostulacionControlador {

    private final ChatPostulacionServicio chatPostulacionServicio;
    private final PostulacionRepositorio postulacionRepositorio;

    public ChatPostulacionControlador(ChatPostulacionServicio chatPostulacionServicio,
            PostulacionRepositorio postulacionRepositorio) {
        this.chatPostulacionServicio = chatPostulacionServicio;
        this.postulacionRepositorio = postulacionRepositorio;
    }

    // 🔹 Endpoint: crear o recuperar chat de postulación
    @PostMapping("/crear/{idPostulacion}")
    public ResponseEntity<Map<String, Object>> crearChat(@PathVariable Long idPostulacion) {
        Postulacion postulacion = postulacionRepositorio.findById(idPostulacion)
                .orElseThrow(() -> new RuntimeException("Postulación no encontrada"));
        ChatPostulacion chat = chatPostulacionServicio.crearChatPostulacionSiNoExiste(postulacion);

        return ResponseEntity.ok(Map.of(
                "idChatPostulacion", chat.getIdChatPostulacion(),
                "activo", chat.getActivo(),
                "idPostulacion", postulacion.getIdPostulacion()
        ));
    }

    // 🔹 Endpoint: obtener mensajes previos
    @GetMapping("/{idChatPostulacion}/mensajes")
    public ResponseEntity<?> obtenerMensajes(@PathVariable Long idChatPostulacion) {
        return ResponseEntity.ok(chatPostulacionServicio.obtenerMensajes(idChatPostulacion));
    }

    // ============================================================
// 📋 Listar chats de postulaciones por usuario
// ============================================================
    @GetMapping("/listar/{idUsuario}")
    public ResponseEntity<?> listarChatsPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(chatPostulacionServicio.listarChatsPorUsuario(idUsuario));
    }

}

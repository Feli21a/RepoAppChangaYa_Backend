package com.changaya.changaya_backend.controladores;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.NotificacionDTO;
import com.changaya.changaya_backend.servicios.NotificacionServicio;
import com.changaya.changaya_backend.servicios.UsuarioDelTokenServicio;

/**
 * RF26: bandeja de notificaciones. El usuario sale siempre del token (401 sin
 * token): nadie puede leer ni marcar las notificaciones de otro.
 * Las nuevas llegan en vivo por WebSocket a {@code /topic/notificaciones/{idUsuario}}.
 */
@RestController
@RequestMapping("/api/notificaciones")
@CrossOrigin(origins = "*")
public class NotificacionControlador {

    private final NotificacionServicio notificacionServicio;
    private final UsuarioDelTokenServicio usuarioDelToken;

    public NotificacionControlador(NotificacionServicio notificacionServicio,
            UsuarioDelTokenServicio usuarioDelToken) {
        this.notificacionServicio = notificacionServicio;
        this.usuarioDelToken = usuarioDelToken;
    }

    /** Las últimas 100, de la más nueva a la más vieja. */
    @GetMapping
    public ResponseEntity<List<NotificacionDTO>> listar(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return ResponseEntity.ok(notificacionServicio.listar(usuarioDelToken.idUsuario(authorization)));
    }

    /** Para el número de la campana: {"cantidad": 3}. */
    @GetMapping("/no-leidas/cantidad")
    public ResponseEntity<Map<String, Long>> contarNoLeidas(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        long cantidad = notificacionServicio.contarNoLeidas(usuarioDelToken.idUsuario(authorization));
        return ResponseEntity.ok(Map.of("cantidad", cantidad));
    }

    /** 400 con {"mensaje"} si no existe o es de otro usuario. */
    @PutMapping("/{idNotificacion}/leida")
    public ResponseEntity<NotificacionDTO> marcarLeida(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long idNotificacion) {
        return ResponseEntity.ok(
                notificacionServicio.marcarLeida(usuarioDelToken.idUsuario(authorization), idNotificacion));
    }

    /** Marca todas como leídas: {"marcadas": 5}. */
    @PutMapping("/leidas")
    public ResponseEntity<Map<String, Integer>> marcarTodasLeidas(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        int marcadas = notificacionServicio.marcarTodasLeidas(usuarioDelToken.idUsuario(authorization));
        return ResponseEntity.ok(Map.of("marcadas", marcadas));
    }
}

package com.changaya.changaya_backend.controladores;

import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.servicios.BloqueoServicio;
import com.changaya.changaya_backend.servicios.UsuarioDelTokenServicio;

/**
 * RF21: bloquear y desbloquear usuarios. Quien bloquea sale siempre del token;
 * el path solo dice a quién.
 */
@RestController
@RequestMapping("/api/bloqueos")
@CrossOrigin(origins = "*")
public class BloqueoControlador {

    private final BloqueoServicio bloqueoServicio;
    private final UsuarioDelTokenServicio usuarioDelToken;

    public BloqueoControlador(BloqueoServicio bloqueoServicio, UsuarioDelTokenServicio usuarioDelToken) {
        this.bloqueoServicio = bloqueoServicio;
        this.usuarioDelToken = usuarioDelToken;
    }

    /** Los usuarios que bloqueé. */
    @GetMapping
    public ResponseEntity<List<UsuarioListaDTO>> listar(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        return ResponseEntity.ok(bloqueoServicio.listarBloqueados(usuarioDelToken.idUsuario(authorization)));
    }

    /**
     * {"bloqueado": true} si yo lo bloqueé (no dice si él me bloqueó a mí) y
     * {"esPropio": true} si es mi propio perfil, para no mostrar "Bloquear".
     */
    @GetMapping("/{idUsuario}")
    public ResponseEntity<Map<String, Boolean>> estado(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long idUsuario) {
        Long yo = usuarioDelToken.idUsuario(authorization);
        return ResponseEntity.ok(Map.of(
                "bloqueado", bloqueoServicio.loBloquee(yo, idUsuario),
                "esPropio", yo.equals(idUsuario)));
    }

    @PostMapping("/{idUsuario}")
    public ResponseEntity<Map<String, Boolean>> bloquear(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long idUsuario) {
        bloqueoServicio.bloquear(usuarioDelToken.idUsuario(authorization), idUsuario);
        return ResponseEntity.ok(Map.of("bloqueado", true));
    }

    @DeleteMapping("/{idUsuario}")
    public ResponseEntity<Map<String, Boolean>> desbloquear(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @PathVariable Long idUsuario) {
        bloqueoServicio.desbloquear(usuarioDelToken.idUsuario(authorization), idUsuario);
        return ResponseEntity.ok(Map.of("bloqueado", false));
    }
}

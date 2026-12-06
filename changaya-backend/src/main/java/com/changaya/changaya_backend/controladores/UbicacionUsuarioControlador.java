package com.changaya.changaya_backend.controladores;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.UbicacionDTO;
import com.changaya.changaya_backend.servicios.UbicacionUsuarioServicio;
import com.changaya.changaya_backend.servicios.UsuarioDelTokenServicio;

/**
 * RF28: la app manda acá el GPS al abrirse. El usuario sale del token.
 * Aparte de UsuarioControlador para no pisar cambios del resto del equipo.
 */
@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UbicacionUsuarioControlador {

    private final UbicacionUsuarioServicio ubicacionServicio;
    private final UsuarioDelTokenServicio usuarioDelToken;

    public UbicacionUsuarioControlador(UbicacionUsuarioServicio ubicacionServicio,
            UsuarioDelTokenServicio usuarioDelToken) {
        this.ubicacionServicio = ubicacionServicio;
        this.usuarioDelToken = usuarioDelToken;
    }

    @PutMapping("/ubicacion")
    public ResponseEntity<Void> actualizarUbicacion(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody UbicacionDTO dto) {
        Long idUsuario = usuarioDelToken.idUsuario(authorization);
        ubicacionServicio.actualizar(idUsuario, dto.getLatitud(), dto.getLongitud());
        return ResponseEntity.noContent().build();
    }
}

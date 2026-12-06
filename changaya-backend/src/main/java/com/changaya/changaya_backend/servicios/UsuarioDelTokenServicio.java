package com.changaya.changaya_backend.servicios;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import io.jsonwebtoken.Claims;

/**
 * Id del usuario que hace el pedido, sacado del token (claim "id").
 *
 * Muchas rutas (/api/changas/**, /api/valoraciones/**) están en permitAll y el
 * filtro JWT no las procesa, así que los endpoints que necesitan saber quién
 * pide leen el header Authorization con este servicio. Sin token válido: 401.
 * Regla del plan: el usuario sale del JWT, no del path ni del body.
 */
@Service
public class UsuarioDelTokenServicio {

    private final JWTServicio jwtServicio;

    public UsuarioDelTokenServicio(JWTServicio jwtServicio) {
        this.jwtServicio = jwtServicio;
    }

    public Long idUsuario(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Falta el token");
        }
        try {
            Claims claims = jwtServicio.validarTokenYObtenerClaims(authorization.substring(7));
            Number id = claims.get("id", Number.class);
            if (id == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token sin id de usuario");
            }
            return id.longValue();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
    }

    /**
     * Como {@link #idUsuario}, pero para endpoints públicos que solo cambian
     * algo si saben quién pide (RF28: ubicación exacta, distancia). Sin token o
     * con token inválido devuelve null en vez de 401.
     */
    public Long idUsuarioOpcional(String authorization) {
        if (authorization == null || authorization.isBlank()) {
            return null;
        }
        try {
            return idUsuario(authorization);
        } catch (ResponseStatusException e) {
            return null;
        }
    }
}

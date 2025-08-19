// services/ReenvioVerificacionServicio.java
package com.changaya.changaya_backend.servicios;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.changaya.changaya_backend.modelos.TokenVerificacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class ReenvioVerificacionServicio {

    private final UsuarioRepositorio usuarioRepo;
    private final TokenVerificacionServicio tokenSrv;
    private final CorreoServicio correoSrv;

    public ReenvioVerificacionServicio(UsuarioRepositorio usuarioRepo,
            TokenVerificacionServicio tokenSrv,
            CorreoServicio correoSrv) {
        this.usuarioRepo = usuarioRepo;
        this.tokenSrv = tokenSrv;
        this.correoSrv = correoSrv;
    }

    @Transactional
    public void reenviar(String email) {
        Usuario u = usuarioRepo.findByEmail(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        if (Boolean.TRUE.equals(u.getVerificado())) {
            return; // opcional: lanzar 409
        }
        tokenSrv.eliminarTokensDeUsuario(u.getIdUsuario());
        TokenVerificacion token = tokenSrv.generarToken(u);
        correoSrv.enviarCorreoVerificacion(u, token);
    }
}

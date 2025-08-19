package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.modelos.TokenVerificacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.TokenVerificacionRepositorio;

@Service
public class TokenVerificacionServicio {

    @Autowired
    private TokenVerificacionRepositorio tokenRepo;

    public TokenVerificacion generarToken(Usuario usuario) {
        TokenVerificacion token = new TokenVerificacion();
        token.setUsuario(usuario);
        token.setToken(UUID.randomUUID().toString());
        token.setFechaExpiracion(LocalDateTime.now().plusHours(24));
        return tokenRepo.save(token);
    }

    public TokenVerificacion validarToken(String valor) {
        return tokenRepo.findByToken(valor)
                .filter(t -> t.getFechaExpiracion().isAfter(LocalDateTime.now()))
                .orElse(null);
    }

    public void eliminar(Long id) {
        tokenRepo.deleteById(id);
    }

    public void eliminarTokensDeUsuario(Long usuarioId) {
        tokenRepo.deleteByUsuarioId(usuarioId);
    }

    public void eliminarExpirados() {
        tokenRepo.deleteByFechaExpiracionBefore(LocalDateTime.now());
    }

}

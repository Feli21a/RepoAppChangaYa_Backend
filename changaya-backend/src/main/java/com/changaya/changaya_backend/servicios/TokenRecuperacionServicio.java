package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.modelos.TokenRecuperacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.TokenRecuperacionRepositorio;

@Service
public class TokenRecuperacionServicio {

    @Autowired
    private TokenRecuperacionRepositorio repositorio;

    public TokenRecuperacion generarToken(Usuario usuario) {
        TokenRecuperacion token = new TokenRecuperacion();
        token.setUsuario(usuario);
        token.setToken(UUID.randomUUID().toString());
        token.setFechaExpiracion(LocalDateTime.now().plusHours(24));
        return repositorio.save(token);
    }

    public TokenRecuperacion validarToken(String valor) {
        return repositorio.findByToken(valor)
                .filter(t -> t.getFechaExpiracion().isAfter(LocalDateTime.now()))
                .orElse(null);
    }

    public void eliminarToken(TokenRecuperacion token) {
        repositorio.delete(token);
    }
}

package com.changaya.changaya_backend.servicios;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class DistintivoVerificadoServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public Optional<Boolean> esUsuarioVerificado(Long idUsuario) {
        return usuarioRepositorio.findById(idUsuario).map(Usuario::getVerificado);
    }

    public void actualizarEstadoVerificado(Long idUsuario, boolean verificado) {
        usuarioRepositorio.findById(idUsuario).ifPresent(usuario -> {
            usuario.setVerificado(verificado);
            usuarioRepositorio.save(usuario);
        });
    }
}


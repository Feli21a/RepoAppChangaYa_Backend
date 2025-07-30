package com.changaya.changaya_backend.servicios;

import com.changaya.changaya_backend.DTOs.EstadoDisponibilidadDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class EstadoDisponibilidadServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public EstadoDisponibilidadDTO cambiarEstadoDisponibilidad(EstadoDisponibilidadDTO dto) {
        Usuario usuario = usuarioRepositorio.findById(dto.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuario no encontrado"));

        usuario.setEstadoDisponibilidad(dto.getDisponible() ? "Disponible" : "Changueando");
        usuarioRepositorio.save(usuario);

        return dto;
    }
}


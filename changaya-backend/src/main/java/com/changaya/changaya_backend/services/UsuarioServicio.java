package com.changaya.changaya_backend.services;

import java.time.LocalDateTime;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.UsuarioRegistroDTO;
import com.changaya.changaya_backend.models.Usuario;
import com.changaya.changaya_backend.repositories.UsuarioRepositorio;
import com.changaya.changaya_backend.utils.SeguridadUtil;

@Service
public class UsuarioServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepository;

    public void registrarUsuario(UsuarioRegistroDTO dto) {
        if (!dto.getContrasena().equals(dto.getConfirmarContrasena())) {
            throw new IllegalArgumentException("Las contraseñas no coinciden");
        }

        if (usuarioRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email ya registrado");
        }

        if (usuarioRepository.existsByNombreUsuario(dto.getNombreUsuario())) {
            throw new IllegalArgumentException("Nombre de usuario ya existe");
        }

        Usuario nuevo = new Usuario();
        nuevo.setNombre(dto.getNombre());
        nuevo.setApellido(dto.getApellido());
        nuevo.setNombreUsuario(dto.getNombreUsuario());
        nuevo.setEmail(dto.getEmail());
        nuevo.setTelefono(dto.getTelefono());
        nuevo.setContrasena(SeguridadUtil.hashPassword(dto.getContrasena()));
        nuevo.setFechaRegistro(LocalDateTime.now());

        usuarioRepository.save(nuevo);
    }
}

package com.changaya.changaya_backend.servicios;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.LoginDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class AutenticacionServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private JWTServicio jwtServicio;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public String autenticar(LoginDTO dto) {
        Optional<Usuario> usuarioOpt = usuarioRepositorio.findByEmail(dto.getIdentificador());

        if (usuarioOpt.isEmpty()) {
            usuarioOpt = usuarioRepositorio.findByEmail(dto.getIdentificador());
        }

        if (usuarioOpt.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado");
        }

        Usuario usuario = usuarioOpt.get();

        if (!passwordEncoder.matches(dto.getContrasena(), usuario.getContrasena())) {
            throw new RuntimeException("Credenciales inválidas");
        }

        // Armamos claims
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", usuario.getIdUsuario());
        claims.put("nombreUsuario", usuario.getNombreUsuario());
        claims.put("email", usuario.getEmail());
        claims.put("rol", usuario.getRol().getNombre());

        return jwtServicio.generarToken(usuario.getNombreUsuario(), claims);
    }
}

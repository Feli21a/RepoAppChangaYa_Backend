package com.changaya.changaya_backend.servicios;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.PerfilPublicoDTO;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class PerfilPublicoServicio {

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public PerfilPublicoDTO obtenerPerfilPublico(Long idUsuario) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        PerfilPublico perfil = perfilPublicoRepositorio.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Este usuario aún no tiene perfil público configurado"));

        String nombreCompleto = usuario.getNombre() + " " + usuario.getApellido();

        List<String> rubros = perfil.getRubros() != null && !perfil.getRubros().isEmpty()
                ? List.of(perfil.getRubros().split(","))
                : List.of();

        return new PerfilPublicoDTO(
                usuario.getIdUsuario(),
                nombreCompleto,
                usuario.getNombreUsuario(),
                perfil.getPromedioValoracion(),
                perfil.getDescripcion(),
                rubros
        );
    }

    // Métodos futuros: actualizarPerfilPublico, crearPerfilPublico, etc.
}

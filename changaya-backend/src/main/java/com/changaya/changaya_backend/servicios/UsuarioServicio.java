package com.changaya.changaya_backend.servicios;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.PerfilPublicoDTO;
import com.changaya.changaya_backend.DTOs.UsuarioPerfilDTO;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class UsuarioServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    public UsuarioPerfilDTO obtenerPerfilPorEmail(String email) {
        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Edad
        int edad = Period.between(usuario.getFechaNacimiento(), LocalDate.now()).getYears();

        // Descripción por defecto
        String descripcion = usuario.getDescripcionPerfil();
        if (descripcion == null || descripcion.isBlank()) {
            descripcion = "Hola mi nombre es " + usuario.getNombre();
        }

        // Imagen genérica
        String imagenPerfilUrl = "https://cdn-icons-png.flaticon.com/512/149/149071.png";

        // Tipo de cuenta (basado en Rol)
        String tipoCuenta = usuario.getRol().getNombre().equalsIgnoreCase("CHANGUERO")
                ? "changuero"
                : "cliente";

        // Valoración (por ahora en 0)
        double valoracion = 0.0;

        return new UsuarioPerfilDTO(
                usuario.getIdUsuario(),
                usuario.getEmail(),
                usuario.getNombre() + " " + usuario.getApellido(),
                usuario.getNombreUsuario(),
                edad,
                usuario.getPais(),
                valoracion,
                descripcion,
                imagenPerfilUrl,
                tipoCuenta
        );
    }

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    public PerfilPublicoDTO obtenerPerfilPublico(Long idUsuario) {
        PerfilPublico perfil = perfilPublicoRepositorio.findByUsuarioIdUsuario(idUsuario)
                .orElseThrow(() -> new RuntimeException("Perfil no encontrado"));

        String nombreCompleto = perfil.getUsuario().getNombre() + " " + perfil.getUsuario().getApellido();

        // Convertir rubros CSV a lista
        List<String> rubros = perfil.getRubros() != null && !perfil.getRubros().isEmpty()
                ? List.of(perfil.getRubros().split(","))
                : List.of();

        return new PerfilPublicoDTO(
                perfil.getUsuario().getIdUsuario(),
                nombreCompleto,
                perfil.getUsuario().getNombreUsuario(),
                perfil.getPromedioValoracion(),
                perfil.getDescripcion(),
                rubros
        );
    }

}

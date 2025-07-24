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

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    public UsuarioPerfilDTO obtenerPerfilPorEmail(String email) {
        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        // Edad
        int edad = Period.between(usuario.getFechaNacimiento(), LocalDate.now()).getYears();

        // Descripción
        String descripcion = usuario.getDescripcionPerfil();
        if (descripcion == null || descripcion.isBlank()) {
            descripcion = "Hola mi nombre es " + usuario.getNombre();
        }

        // Imagen por defecto
        String imagenPerfilUrl = "https://cdn-icons-png.flaticon.com/512/149/149071.png";

        // Tipo de cuenta
        String tipoCuenta = usuario.getRol().getNombre().equalsIgnoreCase("CHANGUERO")
                ? "changuero"
                : "cliente";

        // Valoración por defecto (luego podemos calcularla)
        double valoracion = 0.0;

        // === NUEVO: obtener rubros si es changuero ===
        List<String> rubros = new java.util.ArrayList<>();
        if (tipoCuenta.equals("changuero")) {
            perfilPublicoRepositorio.findByUsuarioIdUsuario(usuario.getIdUsuario())
                    .ifPresent(perfil -> {
                        if (perfil.getRubros() != null && !perfil.getRubros().isBlank()) {
                            rubros.clear();
                            rubros.addAll(List.of(perfil.getRubros().split(",")));
                        }
                    });
        }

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
                tipoCuenta,
                rubros
        );
    }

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

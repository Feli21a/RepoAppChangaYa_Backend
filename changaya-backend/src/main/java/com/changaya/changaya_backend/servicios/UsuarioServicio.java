package com.changaya.changaya_backend.servicios;

import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.DTOs.UsuarioPerfilDTO;
import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ImagenRepositorio;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class UsuarioServicio {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    @Autowired
    private ImagenRepositorio imagenRepositorio;

    public UsuarioPerfilDTO obtenerPerfilPorEmail(String email) {
        Usuario usuario = usuarioRepositorio.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Long idUsuario = usuario.getIdUsuario();
        int edad = Period.between(usuario.getFechaNacimiento(), LocalDate.now()).getYears();

        // Descripción automática si está vacía
        String descripcion = usuario.getDescripcionPerfil();
        if (descripcion == null || descripcion.isBlank()) {
            descripcion = "Hola, soy " + usuario.getNombre() + " " + usuario.getApellido() + " y uso ChangaYa";
            usuario.setDescripcionPerfil(descripcion);
            usuarioRepositorio.save(usuario);
        }

        String imagenPerfilUrl = imagenRepositorio
                .findByUsuarioIdUsuarioAndTipo(idUsuario, com.changaya.changaya_backend.enums.TipoImagen.PERFIL)
                .stream()
                .findFirst()
                .map(imagen -> imagen.getUrl())
                .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png");

        String tipoCuenta = usuario.getRol().getNombre().equalsIgnoreCase("CHANGUERO")
                ? "changuero"
                : "cliente";

        double valoracion = 0.0;

        List<String> rubros = new java.util.ArrayList<>();
        if (tipoCuenta.equals("changuero")) {
            perfilPublicoRepositorio.findByUsuarioIdUsuario(idUsuario)
                    .ifPresent(perfil -> {
                        if (perfil.getRubros() != null && !perfil.getRubros().isBlank()) {
                            rubros.clear();
                            rubros.addAll(List.of(perfil.getRubros().split(",")));
                        }
                    });
        }

        List<String> urlsPortafolio = imagenRepositorio
                .findByUsuarioIdUsuarioAndTipo(idUsuario, TipoImagen.PORTFOLIO)
                .stream()
                .map(imagen -> imagen.getUrl())
                .toList();

        return new UsuarioPerfilDTO(
                idUsuario,
                usuario.getEmail(),
                usuario.getNombre() + " " + usuario.getApellido(),
                usuario.getNombreUsuario(),
                edad,
                usuario.getPais(),
                valoracion,
                descripcion,
                imagenPerfilUrl,
                tipoCuenta,
                rubros,
                urlsPortafolio,
                usuario.getVerificado()
        );
    }

    public List<UsuarioListaDTO> obtenerTodos() {
        List<Usuario> usuarios = usuarioRepositorio.findAll();

        return usuarios.stream()
                .map(usuario -> new UsuarioListaDTO(
                usuario.getIdUsuario(),
                usuario.getNombre() + " " + usuario.getApellido(),
                usuario.getNombreUsuario()
        ))
                .toList();
    }

}

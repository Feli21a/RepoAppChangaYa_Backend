package com.changaya.changaya_backend.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Period;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.changaya.changaya_backend.DTOs.PerfilPublicoDTO;
import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ImagenRepositorio;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class PerfilPublicoServicio {

    @Autowired
    private PerfilPublicoRepositorio perfilPublicoRepositorio;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private ImagenRepositorio imagenRepositorio;

    @Autowired
    private EstadisticasPerfilServicio estadisticasPerfilServicio;

    public PerfilPublicoDTO obtenerPerfilPublico(Long idUsuario) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "No se encontró un usuario con ID: " + idUsuario
        ));

        PerfilPublico perfil = perfilPublicoRepositorio.findByUsuarioIdUsuario(idUsuario).orElse(null);

        String nombreCompleto = usuario.getNombre() + " " + usuario.getApellido();
        BigDecimal valoracion = perfil != null ? perfil.getPromedioValoracion() : BigDecimal.ZERO;
        String descripcion = (perfil != null && perfil.getDescripcion() != null)
                ? perfil.getDescripcion()
                : "Hola, soy " + usuario.getNombre() + " y uso ChangaYa.";
        List<String> rubros = (perfil != null && perfil.getRubros() != null && !perfil.getRubros().isEmpty())
                ? List.of(perfil.getRubros().split(","))
                : List.of();

        // Calcular edad
        int edad = usuario.getFechaNacimiento() != null
                ? Period.between(usuario.getFechaNacimiento(), LocalDate.now()).getYears()
                : 0;

        // Obtener país
        String pais = usuario.getPais() != null ? usuario.getPais() : "-";
        String urlImagenPerfil = imagenRepositorio
                .findByUsuarioIdUsuarioAndTipo(idUsuario, TipoImagen.PERFIL)
                .stream()
                .findFirst()
                .map(imagen -> imagen.getUrl())
                .orElse("https://cdn-icons-png.flaticon.com/512/149/149071.png");

        List<String> urlsPortafolio = imagenRepositorio
                .findByUsuarioIdUsuarioAndTipo(idUsuario, TipoImagen.PORTFOLIO)
                .stream()
                .map(imagen -> imagen.getUrl())
                .toList();

        return new PerfilPublicoDTO(
                usuario.getIdUsuario(),
                nombreCompleto,
                usuario.getNombreUsuario(),
                valoracion,
                descripcion,
                rubros,
                edad,
                pais,
                urlImagenPerfil,
                urlsPortafolio,
                usuario.getRol().getNombre(),
                usuario.getVerificado(),
                estadisticasPerfilServicio.fechaRegistro(usuario),
                estadisticasPerfilServicio.changasRealizadas(usuario)
        );

    }

    
}

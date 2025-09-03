package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ValoracionRequestDTO;
import com.changaya.changaya_backend.DTOs.ValoracionResponseDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.Valoracion;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.ValoracionRepositorio;

@Service
public class ValoracionServicio {

    private final ValoracionRepositorio valoracionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;

    @Autowired
    public ValoracionServicio(ValoracionRepositorio valoracionRepositorio, UsuarioRepositorio usuarioRepositorio) {
        this.valoracionRepositorio = valoracionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
    }

    // Crear valoración
    public ValoracionResponseDTO registrarValoracion(ValoracionRequestDTO dto) {
        Usuario emisor = usuarioRepositorio.findById(dto.getIdEmisor())
                .orElseThrow(() -> new RuntimeException("Emisor no encontrado"));
        Usuario receptor = usuarioRepositorio.findById(dto.getIdReceptor())
                .orElseThrow(() -> new RuntimeException("Receptor no encontrado"));

        Valoracion valoracion = new Valoracion(
                null,
                emisor,
                receptor,
                dto.getPuntuacion(),
                dto.getComentario(),
                dto.getCalidadTrabajo(),
                dto.getProfesionalismo(),
                dto.getComunicacion(),
                LocalDateTime.now()
        );

        Valoracion guardada = valoracionRepositorio.save(valoracion);

        return mapToResponseDTO(guardada);
    }

    // Listar valoraciones de un usuario
    public List<ValoracionResponseDTO> obtenerValoracionesDeUsuario(Long idUsuario) {
        List<Valoracion> valoraciones = valoracionRepositorio.findByReceptorIdUsuario(idUsuario);
        return valoraciones.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // Calcular promedio
    public Double calcularPromedio(Long idUsuario) {
        return valoracionRepositorio.calcularPromedioPorUsuario(idUsuario);
    }

    // Mapper interno
    private ValoracionResponseDTO mapToResponseDTO(Valoracion valoracion) {
        ValoracionResponseDTO dto = new ValoracionResponseDTO();
        dto.setIdValoracion(valoracion.getIdValoracion());
        dto.setPuntuacion(valoracion.getPuntuacion());
        dto.setComentario(valoracion.getComentario());
        dto.setCalidadTrabajo(valoracion.getCalidadTrabajo());
        dto.setProfesionalismo(valoracion.getProfesionalismo());
        dto.setComunicacion(valoracion.getComunicacion());
        dto.setFechaValoracion(valoracion.getFechaValoracion());

        // Emisor
        dto.setIdEmisor(valoracion.getEmisor().getIdUsuario());
        dto.setNombreUsuarioEmisor(valoracion.getEmisor().getNombreUsuario());
        if (valoracion.getEmisor().getImagenPerfil() != null) {
            dto.setUrlImagenEmisor(valoracion.getEmisor().getImagenPerfil().getUrl());
        }

        // Receptor
        dto.setIdReceptor(valoracion.getReceptor().getIdUsuario());
        dto.setNombreUsuarioReceptor(valoracion.getReceptor().getNombreUsuario());

        return dto;
    }

}

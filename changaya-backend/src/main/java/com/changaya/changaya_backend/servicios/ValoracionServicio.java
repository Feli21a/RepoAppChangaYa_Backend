package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.IA.ValoracionIAResultadoDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIASolicitudDTO;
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
    private final ValoracionIAServicio valoracionIAServicio;

    @Autowired
    public ValoracionServicio(
            ValoracionRepositorio valoracionRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            ValoracionIAServicio valoracionIAServicio) {
        this.valoracionRepositorio = valoracionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.valoracionIAServicio = valoracionIAServicio;
    }

    // 🔹 Registrar valoración manual (sin IA)
    public ValoracionResponseDTO registrarValoracionManual(ValoracionRequestDTO dto) {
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
                LocalDateTime.now(),
                dto.isRecomendado(),
                null // nuevo campo
        );

        Valoracion guardada = valoracionRepositorio.save(valoracion);

        return mapToResponseDTO(guardada);
    }

    // 🔹 Registrar valoración usando IA
    public ValoracionResponseDTO registrarValoracionIA(Long idEmisor, Long idReceptor, ValoracionIASolicitudDTO dtoIA) {
        Usuario emisor = usuarioRepositorio.findById(idEmisor)
                .orElseThrow(() -> new RuntimeException("Emisor no encontrado"));
        Usuario receptor = usuarioRepositorio.findById(idReceptor)
                .orElseThrow(() -> new RuntimeException("Receptor no encontrado"));

        // Pedimos a la IA los puntajes
        ValoracionIAResultadoDTO resultadoIA = valoracionIAServicio.generarValoracion(dtoIA);

        Valoracion valoracion = new Valoracion(
                null,
                emisor,
                receptor,
                resultadoIA.getPuntuacion(), // ✅ promedio de la IA
                dtoIA.getComentario(), // comentario ingresado por el usuario
                resultadoIA.getCalidadTrabajo(),
                resultadoIA.getProfesionalismo(),
                resultadoIA.getComunicacion(),
                LocalDateTime.now(),
                resultadoIA.isRecomendado(),
                resultadoIA.getResumenIA() // ✅ comentario generado por IA
        );

        Valoracion guardada = valoracionRepositorio.save(valoracion);
        return mapToResponseDTO(guardada);
    }

    // 🔹 Listar valoraciones de un usuario
    public List<ValoracionResponseDTO> obtenerValoracionesDeUsuario(Long idUsuario) {
        List<Valoracion> valoraciones = valoracionRepositorio.findByReceptorIdUsuario(idUsuario);
        return valoraciones.stream()
                .map(this::mapToResponseDTO)
                .collect(Collectors.toList());
    }

    // 🔹 Calcular promedio
    public Double calcularPromedio(Long idUsuario) {
        return valoracionRepositorio.calcularPromedioPorUsuario(idUsuario);
    }

    // 🔹 Mapper
    private ValoracionResponseDTO mapToResponseDTO(Valoracion valoracion) {
        ValoracionResponseDTO dto = new ValoracionResponseDTO();
        dto.setIdValoracion(valoracion.getIdValoracion());
        dto.setPuntuacion(valoracion.getPuntuacion());
        dto.setComentario(valoracion.getComentario());
        dto.setCalidadTrabajo(valoracion.getCalidadTrabajo());
        dto.setProfesionalismo(valoracion.getProfesionalismo());
        dto.setComunicacion(valoracion.getComunicacion());
        dto.setFechaValoracion(valoracion.getFechaValoracion());
        dto.setRecomendado(valoracion.isRecomendado());
        dto.setResumenIA(valoracion.getResumenIA());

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

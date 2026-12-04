package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.IA.ValoracionIAResultadoDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIASolicitudDTO;
import com.changaya.changaya_backend.DTOs.ValoracionPendienteDTO;
import com.changaya.changaya_backend.DTOs.ValoracionRequestDTO;
import com.changaya.changaya_backend.DTOs.ValoracionResponseDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.eventos.ValoracionRecibidaEvent;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.Valoracion;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.ValoracionRepositorio;

@Service
public class ValoracionServicio {

    private final ValoracionRepositorio valoracionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final ValoracionIAServicio valoracionIAServicio;

    @Autowired
    private ChangaRepositorio changaRepositorio;

    // Eventos del ciclo de vida (paquete eventos/).
    @Autowired
    private ApplicationEventPublisher eventos;

    @Autowired
    public ValoracionServicio(
            ValoracionRepositorio valoracionRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            ValoracionIAServicio valoracionIAServicio) {
        this.valoracionRepositorio = valoracionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.valoracionIAServicio = valoracionIAServicio;
    }

    public ValoracionResponseDTO registrarValoracionManual(ValoracionRequestDTO dto) {
        Usuario emisor = usuarioRepositorio.findById(dto.getIdEmisor())
                .orElseThrow(() -> new RuntimeException("Emisor no encontrado"));
        Usuario receptor = usuarioRepositorio.findById(dto.getIdReceptor())
                .orElseThrow(() -> new RuntimeException("Receptor no encontrado"));

        Changa changa = changaRepositorio.findById(dto.getIdChanga())
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));
        validarPuedeValorar(changa, emisor.getIdUsuario(), receptor.getIdUsuario());

        Valoracion valoracion = new Valoracion(
                changa,
                emisor,
                receptor,
                dto.getPuntuacion(),
                dto.getComentario(),
                dto.getCalidadTrabajo(),
                dto.getProfesionalismo(),
                dto.getComunicacion(),
                LocalDateTime.now(),
                dto.isRecomendado(),
                null
        );

        Valoracion guardada = valoracionRepositorio.save(valoracion);
        eventos.publishEvent(new ValoracionRecibidaEvent(
                guardada.getIdValoracion(), receptor.getIdUsuario()));
        return mapToResponseDTO(guardada);
    }

    // Registrar valoración usando IA
    public ValoracionResponseDTO registrarValoracionIA(Long idEmisor, Long idReceptor, ValoracionIASolicitudDTO dtoIA) {
        Usuario emisor = usuarioRepositorio.findById(idEmisor)
                .orElseThrow(() -> new RuntimeException("Emisor no encontrado"));
        Usuario receptor = usuarioRepositorio.findById(idReceptor)
                .orElseThrow(() -> new RuntimeException("Receptor no encontrado"));
        Changa changa = changaRepositorio.findById(dtoIA.getIdChanga())
                .orElseThrow(() -> new RuntimeException("Changa no encontrada"));

        // Se valida antes de llamar a la IA: no gastar una consulta en algo que no va.
        validarPuedeValorar(changa, emisor.getIdUsuario(), receptor.getIdUsuario());

        // Pedimos a la IA los puntajes
        ValoracionIAResultadoDTO resultadoIA = valoracionIAServicio.generarValoracion(dtoIA);

        Valoracion valoracion = new Valoracion(
                changa,
                emisor,
                receptor,
                resultadoIA.getPuntuacion(),
                dtoIA.getComentario(),
                resultadoIA.getCalidadTrabajo(),
                resultadoIA.getProfesionalismo(),
                resultadoIA.getComunicacion(),
                LocalDateTime.now(),
                resultadoIA.isRecomendado(),
                resultadoIA.getResumenIA()
        );

        Valoracion guardada = valoracionRepositorio.save(valoracion);
        eventos.publishEvent(new ValoracionRecibidaEvent(
                guardada.getIdValoracion(), receptor.getIdUsuario()));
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

    /**
     * RF51: valoraciones bilaterales. El cliente valora al changuero y el
     * changuero al cliente, una sola vez por changa cada uno, y solo cuando la
     * changa está FINALIZADA.
     */
    void validarPuedeValorar(Changa changa, Long idEmisor, Long idReceptor) {
        if (changa.getEstado() != EstadoChanga.FINALIZADA) {
            throw new ReglaNegocioException("Vas a poder valorar cuando la changa esté finalizada.");
        }

        Usuario changuero = changa.getChangueroAsignado();
        Long idCliente = changa.getUsuario() != null ? changa.getUsuario().getIdUsuario() : null;
        Long idChanguero = changuero != null ? changuero.getIdUsuario() : null;
        boolean clienteAChanguero = idEmisor.equals(idCliente) && idReceptor.equals(idChanguero);
        boolean changueroACliente = idEmisor.equals(idChanguero) && idReceptor.equals(idCliente);
        if (!clienteAChanguero && !changueroACliente) {
            throw new ReglaNegocioException("Solo se pueden valorar entre sí quienes hicieron la changa.");
        }

        if (valoracionRepositorio.existeValoracionEntreUsuarios(changa.getIdChanga(), idEmisor, idReceptor)) {
            throw new ReglaNegocioException("Ya valoraste esta changa.");
        }
    }

    // Mapper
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

    public List<ValoracionPendienteDTO> obtenerPendientes(Long idUsuarioActual) {
        List<Changa> changasFinalizadas = changaRepositorio.findChangasFinalizadasRelacionadas(idUsuarioActual);

        List<ValoracionPendienteDTO> pendientes = new ArrayList<>();

        for (Changa c : changasFinalizadas) {
            Usuario cliente = c.getUsuario();
            Usuario changuero = c.getChangueroAsignado();

            if (changuero == null) {
                continue;
            }

            // determinar a quién debe valorar el usuario actual
            Usuario receptor = cliente.getIdUsuario().equals(idUsuarioActual) ? changuero : cliente;

            boolean yaValorado = valoracionRepositorio.existeValoracionEntreUsuarios(
                    c.getIdChanga(),
                    idUsuarioActual,
                    receptor.getIdUsuario()
            );

            if (!yaValorado) {
                String foto = receptor.getImagenPerfil() != null
                        ? receptor.getImagenPerfil().getUrl()
                        : "https://cdn-icons-png.flaticon.com/512/149/149071.png";

                pendientes.add(new ValoracionPendienteDTO(
                        c.getIdChanga(),
                        c.getTitulo(),
                        receptor.getIdUsuario(),
                        receptor.getNombreUsuario(),
                        foto
                ));
            }
        }

        return pendientes;
    }

}

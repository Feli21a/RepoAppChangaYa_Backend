package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import com.changaya.changaya_backend.DTOs.IA.ValoracionIASolicitudDTO;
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

/** RF51: cliente y changuero se valoran entre sí, una vez por changa cada uno. */
class ValoracionServicioBilateralTest {

    private static final Long CLIENTE = 1L;
    private static final Long CHANGUERO = 2L;
    private static final Long OTRO = 3L;

    private ValoracionRepositorio valoracionRepositorio;
    private ValoracionIAServicio valoracionIAServicio;
    private ApplicationEventPublisher eventos;
    private ValoracionServicio servicio;
    private Changa changa;

    @BeforeEach
    void preparar() {
        valoracionRepositorio = mock(ValoracionRepositorio.class);
        UsuarioRepositorio usuarioRepositorio = mock(UsuarioRepositorio.class);
        ChangaRepositorio changaRepositorio = mock(ChangaRepositorio.class);
        valoracionIAServicio = mock(ValoracionIAServicio.class);
        eventos = mock(ApplicationEventPublisher.class);

        servicio = new ValoracionServicio(valoracionRepositorio, usuarioRepositorio, valoracionIAServicio);
        ReflectionTestUtils.setField(servicio, "changaRepositorio", changaRepositorio);
        ReflectionTestUtils.setField(servicio, "eventos", eventos);

        for (Long id : new Long[] {CLIENTE, CHANGUERO, OTRO}) {
            when(usuarioRepositorio.findById(id)).thenReturn(Optional.of(usuario(id)));
        }

        changa = new Changa();
        changa.setId(10L);
        changa.setUsuario(usuario(CLIENTE));
        changa.setChangueroAsignado(usuario(CHANGUERO));
        changa.setEstado(EstadoChanga.FINALIZADA);
        changa.setFechaCreacion(LocalDateTime.now());
        when(changaRepositorio.findById(10L)).thenReturn(Optional.of(changa));

        when(valoracionRepositorio.save(any(Valoracion.class))).thenAnswer(i -> {
            Valoracion v = i.getArgument(0);
            v.setIdValoracion(99L);
            return v;
        });
    }

    private ValoracionRequestDTO pedido(Long emisor, Long receptor) {
        ValoracionRequestDTO dto = new ValoracionRequestDTO();
        dto.setIdEmisor(emisor);
        dto.setIdReceptor(receptor);
        dto.setIdChanga(10L);
        dto.setPuntuacion(5);
        return dto;
    }

    @Test
    void elClienteValoraAlChanguero() {
        ValoracionResponseDTO r = servicio.registrarValoracionManual(pedido(CLIENTE, CHANGUERO));

        assertEquals(CHANGUERO, r.getIdReceptor());
        verify(eventos).publishEvent(new ValoracionRecibidaEvent(99L, CHANGUERO));
    }

    @Test
    void elChangueroTambienValoraAlCliente() {
        ValoracionResponseDTO r = servicio.registrarValoracionManual(pedido(CHANGUERO, CLIENTE));

        assertEquals(CLIENTE, r.getIdReceptor());
        verify(eventos).publishEvent(new ValoracionRecibidaEvent(99L, CLIENTE));
    }

    @Test
    void noSePuedeValorarDosVecesLaMismaChanga() {
        when(valoracionRepositorio.existeValoracionEntreUsuarios(10L, CLIENTE, CHANGUERO)).thenReturn(true);

        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarValoracionManual(pedido(CLIENTE, CHANGUERO)));
        assertEquals("Ya valoraste esta changa.", e.getMessage());
        verify(valoracionRepositorio, never()).save(any());
    }

    @Test
    void soloSeValoraConLaChangaFinalizada() {
        changa.setEstado(EstadoChanga.PENDIENTE_CONFIRMACION);

        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarValoracionManual(pedido(CLIENTE, CHANGUERO)));
        verify(valoracionRepositorio, never()).save(any());
    }

    @Test
    void alguienQueNoHizoLaChangaNoPuedeValorar() {
        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarValoracionManual(pedido(OTRO, CHANGUERO)));
        // Ni valorarse a sí mismo.
        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarValoracionManual(pedido(CLIENTE, CLIENTE)));
        verify(valoracionRepositorio, never()).save(any());
    }

    @Test
    void conIASeValidaAntesDeConsultarla() {
        when(valoracionRepositorio.existeValoracionEntreUsuarios(10L, CHANGUERO, CLIENTE)).thenReturn(true);
        ValoracionIASolicitudDTO dto = new ValoracionIASolicitudDTO();
        dto.setIdChanga(10L);

        assertThrows(ReglaNegocioException.class,
                () -> servicio.registrarValoracionIA(CHANGUERO, CLIENTE, dto));
        verify(valoracionIAServicio, never()).generarValoracion(any());
    }

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario("usuario" + id);
        return u;
    }
}

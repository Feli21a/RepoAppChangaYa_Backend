package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.MotivoCancelacion;
import com.changaya.changaya_backend.eventos.ChangaCanceladaPorChangueroEvent;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.CancelacionChanga;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.ChangaTradicional;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.modelos.Rol;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.CancelacionChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaExpressRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaTradicionalRepositorio;
import com.changaya.changaya_backend.repositorios.PostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

/** RF13: el changuero cancela con motivo, la changa se reabre y se cierra el chat. */
class ChangaServicioCancelacionTest {

    private static final Long CLIENTE = 1L;
    private static final Long CHANGUERO = 2L;
    private static final Long OTRO_POSTULANTE = 3L;

    private ChangaRepositorio changaRepositorio;
    private PostulacionRepositorio postulacionRepositorio;
    private CancelacionChangaRepositorio cancelacionRepositorio;
    private ChatServicio chatServicio;
    private ApplicationEventPublisher eventos;
    private ChangaServicio servicio;
    private Changa changa;
    private Postulacion suya;
    private Postulacion otra;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        postulacionRepositorio = mock(PostulacionRepositorio.class);
        cancelacionRepositorio = mock(CancelacionChangaRepositorio.class);
        chatServicio = mock(ChatServicio.class);
        eventos = mock(ApplicationEventPublisher.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                mock(UsuarioRepositorio.class),
                mock(RubroRepositorio.class),
                mock(ChangaTradicionalRepositorio.class),
                mock(ChangaExpressRepositorio.class),
                postulacionRepositorio,
                mock(ValoracionServicio.class),
                chatServicio,
                mock(UsuarioRubroRepositorio.class),
                mock(ChatPostulacionServicio.class),
                mock(ImagenServicio.class),
                cancelacionRepositorio,
                eventos);

        changa = new Changa();
        changa.setId(10L);
        changa.setUsuario(usuario(CLIENTE, "CLIENTE"));
        changa.setChangueroAsignado(usuario(CHANGUERO, "CHANGUERO"));
        Rubro rubro = new Rubro();
        rubro.setIdRubro(1L);
        rubro.setNombre("Plomería");
        changa.setRubro(rubro);
        changa.setTipoChanga("TRADICIONAL");
        changa.setEstado(EstadoChanga.EN_CURSO);
        changa.setTitulo("Arreglar canilla");
        changa.setDescripcion("Pierde agua");
        changa.setUbicacion("Pocitos");
        changa.setFechaCreacion(LocalDateTime.now().minusDays(5));

        ChangaTradicional ct = new ChangaTradicional();
        ct.setChanga(changa);
        suya = new Postulacion(ct, usuario(CHANGUERO, "CHANGUERO"), LocalDateTime.now(), "ACEPTADA");
        otra = new Postulacion(ct, usuario(OTRO_POSTULANTE, "CHANGUERO"), LocalDateTime.now(), "RECHAZADA");

        when(changaRepositorio.findById(10L)).thenReturn(Optional.of(changa));
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
        when(postulacionRepositorio.findByChangaTradicional_Changa_IdChanga(10L)).thenReturn(List.of(suya, otra));
    }

    @Test
    void elChangueroCancelaYLaChangaSeReabre() {
        LocalDateTime antes = changa.getFechaCreacion();

        DetalleChangaDTO detalle = servicio.cancelarPorChanguero(10L, CHANGUERO, "imprevisto_personal", null);

        assertEquals(EstadoChanga.ACTIVA, changa.getEstado());
        assertEquals("ACTIVA", detalle.getEstado());
        assertNull(changa.getChangueroAsignado());
        // El plazo de expiración (RF54) vuelve a correr desde ahora.
        assertTrue(changa.getFechaCreacion().isAfter(antes));
        verify(chatServicio).deshabilitarChatPorChanga(10L);
        verify(eventos).publishEvent(new ChangaCanceladaPorChangueroEvent(
                10L, CLIENTE, CHANGUERO, MotivoCancelacion.IMPREVISTO_PERSONAL));

        ArgumentCaptor<CancelacionChanga> guardada = ArgumentCaptor.forClass(CancelacionChanga.class);
        verify(cancelacionRepositorio).save(guardada.capture());
        assertEquals(MotivoCancelacion.IMPREVISTO_PERSONAL, guardada.getValue().getMotivo());
        assertEquals(EstadoChanga.EN_CURSO, guardada.getValue().getEstadoAnterior());
    }

    @Test
    void enTradicionalLosOtrosPostulantesVuelvenAPendiente() {
        servicio.cancelarPorChanguero(10L, CHANGUERO, "PROBLEMA_DE_SALUD", null);

        assertEquals("CANCELADA", suya.getEstado());
        assertEquals("PENDIENTE", otra.getEstado());
    }

    @Test
    void soloElChangueroAsignadoPuedeCancelar() {
        assertThrows(ReglaNegocioException.class,
                () -> servicio.cancelarPorChanguero(10L, CLIENTE, "OTRO", "no quiero"));
        assertEquals(EstadoChanga.EN_CURSO, changa.getEstado());
        verify(cancelacionRepositorio, never()).save(any());
    }

    @Test
    void elMotivoEsObligatorioYValido() {
        assertThrows(ReglaNegocioException.class,
                () -> servicio.cancelarPorChanguero(10L, CHANGUERO, null, null));
        assertThrows(ReglaNegocioException.class,
                () -> servicio.cancelarPorChanguero(10L, CHANGUERO, "PORQUE_SI", null));
        verify(cancelacionRepositorio, never()).save(any());
    }

    @Test
    void conOtroMotivoHayQueContarlo() {
        assertThrows(ReglaNegocioException.class,
                () -> servicio.cancelarPorChanguero(10L, CHANGUERO, "OTRO", "   "));

        servicio.cancelarPorChanguero(10L, CHANGUERO, "OTRO", " Me mudé ");
        ArgumentCaptor<CancelacionChanga> guardada = ArgumentCaptor.forClass(CancelacionChanga.class);
        verify(cancelacionRepositorio).save(guardada.capture());
        assertEquals("Me mudé", guardada.getValue().getDetalle());
    }

    @Test
    void siYaLaDioPorTerminadaNoPuedeCancelar() {
        changa.setEstado(EstadoChanga.PENDIENTE_CONFIRMACION);

        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.cancelarPorChanguero(10L, CHANGUERO, "IMPREVISTO_PERSONAL", null));
        assertEquals("Ya la diste por terminada: esperá la respuesta del cliente.", e.getMessage());
    }

    @Test
    void quienCanceloNoLaPuedeVolverATomar() {
        changa.setChangueroAsignado(null);
        changa.setEstado(EstadoChanga.ACTIVA);
        when(cancelacionRepositorio.existsByChanga_IdChangaAndChanguero_IdUsuario(10L, CHANGUERO))
                .thenReturn(true);

        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.validarPuedeTomarChanga(usuario(CHANGUERO, "CHANGUERO"), changa));
        assertEquals("Cancelaste esta changa antes: no la podés volver a tomar.", e.getMessage());
    }

    private static Usuario usuario(Long id, String rol) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario("usuario" + id);
        u.setRol(new Rol(id, rol, null));
        return u;
    }
}

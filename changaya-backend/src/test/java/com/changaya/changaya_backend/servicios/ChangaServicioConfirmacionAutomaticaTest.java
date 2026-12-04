package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.eventos.FinalizacionAutomaticaEvent;
import com.changaya.changaya_backend.eventos.RecordatorioConfirmacionEvent;
import com.changaya.changaya_backend.eventos.ValoracionesHabilitadasEvent;
import com.changaya.changaya_backend.modelos.Changa;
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

/** RF55: recordatorio a las 24 h y confirmación automática a las 48 h. */
class ChangaServicioConfirmacionAutomaticaTest {

    private static final Long CLIENTE = 1L;
    private static final Long CHANGUERO = 2L;
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 5, 12, 0);
    private static final LocalDateTime SOLICITUD = AHORA.minusHours(49);

    private ChangaRepositorio changaRepositorio;
    private ChatServicio chatServicio;
    private ApplicationEventPublisher eventos;
    private ChangaServicio servicio;
    private Changa changa;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        chatServicio = mock(ChatServicio.class);
        eventos = mock(ApplicationEventPublisher.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                mock(UsuarioRepositorio.class),
                mock(RubroRepositorio.class),
                mock(ChangaTradicionalRepositorio.class),
                mock(ChangaExpressRepositorio.class),
                mock(PostulacionRepositorio.class),
                mock(ValoracionServicio.class),
                chatServicio,
                mock(UsuarioRubroRepositorio.class),
                mock(ChatPostulacionServicio.class),
                mock(ImagenServicio.class),
                mock(CancelacionChangaRepositorio.class),
                eventos);

        changa = new Changa();
        changa.setId(10L);
        changa.setUsuario(usuario(CLIENTE));
        changa.setChangueroAsignado(usuario(CHANGUERO));
        Rubro rubro = new Rubro();
        rubro.setIdRubro(1L);
        rubro.setNombre("Plomería");
        changa.setRubro(rubro);
        changa.setTipoChanga("TRADICIONAL");
        changa.setEstado(EstadoChanga.PENDIENTE_CONFIRMACION);
        changa.setTitulo("Arreglar canilla");
        changa.setDescripcion("Pierde agua");
        changa.setUbicacion("Pocitos");
        changa.setFechaCreacion(AHORA.minusDays(3));
        changa.setFechaSolicitudFinalizacion(SOLICITUD);

        when(changaRepositorio.findById(10L)).thenReturn(Optional.of(changa));
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
    }

    private void vencidasDesde(LocalDateTime limite, List<Changa> resultado) {
        when(changaRepositorio.findByEstadoAndFechaSolicitudFinalizacionBefore(
                eq(EstadoChanga.PENDIENTE_CONFIRMACION), eq(limite))).thenReturn(resultado);
    }

    @Test
    void cierraLasQueSuperaronLas48Horas() {
        vencidasDesde(AHORA.minusHours(48), List.of(changa));

        int cerradas = servicio.confirmarFinalizacionesVencidas(AHORA);

        assertEquals(1, cerradas);
        assertEquals(EstadoChanga.FINALIZADA, changa.getEstado());
        assertEquals(AHORA, changa.getFechaFinalizacion());
        assertTrue(changa.isFinalizadaAutomaticamente());
        verify(chatServicio).deshabilitarChatPorChanga(10L);
        verify(eventos).publishEvent(new ChangaEstadoCambiadoEvent(
                10L, EstadoChanga.PENDIENTE_CONFIRMACION, EstadoChanga.FINALIZADA));
        verify(eventos).publishEvent(new FinalizacionAutomaticaEvent(10L, CLIENTE, CHANGUERO));
        verify(eventos).publishEvent(new ValoracionesHabilitadasEvent(10L, CLIENTE, CHANGUERO));
    }

    @Test
    void siNoHayVencidasNoHaceNada() {
        vencidasDesde(AHORA.minusHours(48), List.of());

        assertEquals(0, servicio.confirmarFinalizacionesVencidas(AHORA));
        assertEquals(EstadoChanga.PENDIENTE_CONFIRMACION, changa.getEstado());
        verify(eventos, never()).publishEvent(any());
        verify(chatServicio, never()).deshabilitarChatPorChanga(any());
    }

    @Test
    void elRecordatorioSeMandaUnaSolaVez() {
        vencidasDesde(AHORA.minusHours(24), List.of(changa));

        assertEquals(1, servicio.enviarRecordatoriosConfirmacion(AHORA));
        assertEquals(0, servicio.enviarRecordatoriosConfirmacion(AHORA));

        assertTrue(changa.isRecordatorioConfirmacionEnviado());
        verify(eventos, times(1)).publishEvent(new RecordatorioConfirmacionEvent(
                10L, CLIENTE, CHANGUERO, SOLICITUD.plusHours(48)));
    }

    @Test
    void siElClienteRechazaSeReiniciaElRecordatorio() {
        changa.setRecordatorioConfirmacionEnviado(true);

        servicio.rechazarFinalizacion(10L, CLIENTE);

        assertFalse(changa.isRecordatorioConfirmacionEnviado());
        assertEquals(EstadoChanga.EN_CURSO, changa.getEstado());
    }

    @Test
    void elDetalleTraeLaFechaLimite() {
        DetalleChangaDTO detalle = servicio.obtenerDetalleChanga(10L);
        assertEquals(SOLICITUD.plusHours(48), detalle.getFechaLimiteConfirmacion());
        assertFalse(detalle.isFinalizadaAutomaticamente());

        changa.setEstado(EstadoChanga.EN_CURSO);
        assertNull(servicio.obtenerDetalleChanga(10L).getFechaLimiteConfirmacion());
    }

    @Test
    void laConfirmacionDelClienteNoEsAutomatica() {
        servicio.confirmarFinalizacion(10L, CLIENTE);

        assertEquals(EstadoChanga.FINALIZADA, changa.getEstado());
        assertFalse(changa.isFinalizadaAutomaticamente());
        // RF51: al finalizar se habilitan las valoraciones de los dos lados.
        verify(eventos).publishEvent(new ValoracionesHabilitadasEvent(10L, CLIENTE, CHANGUERO));
    }

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario("usuario" + id);
        return u;
    }
}

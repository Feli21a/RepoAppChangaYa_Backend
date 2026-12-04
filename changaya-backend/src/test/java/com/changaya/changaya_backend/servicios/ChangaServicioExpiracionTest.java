package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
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
import com.changaya.changaya_backend.eventos.ChangaExpiradaEvent;
import com.changaya.changaya_backend.eventos.ChangaPublicadaEvent;
import com.changaya.changaya_backend.eventos.ChangaRepublicadaEvent;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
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

/** RF54: expiración de changas que nadie tomó y re-publicación. */
class ChangaServicioExpiracionTest {

    private static final Long CLIENTE = 1L;
    private static final Long OTRO = 3L;
    private static final LocalDateTime AHORA = LocalDateTime.of(2026, 12, 5, 12, 0);

    private ChangaRepositorio changaRepositorio;
    private ApplicationEventPublisher eventos;
    private ChangaServicio servicio;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        eventos = mock(ApplicationEventPublisher.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                mock(UsuarioRepositorio.class),
                mock(RubroRepositorio.class),
                mock(ChangaTradicionalRepositorio.class),
                mock(ChangaExpressRepositorio.class),
                mock(PostulacionRepositorio.class),
                mock(ValoracionServicio.class),
                mock(ChatServicio.class),
                mock(UsuarioRubroRepositorio.class),
                mock(ChatPostulacionServicio.class),
                mock(ImagenServicio.class),
                mock(CancelacionChangaRepositorio.class),
                eventos);
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
        when(changaRepositorio.findByEstadoAndTipoChangaIgnoreCaseAndFechaCreacionBefore(any(), any(), any()))
                .thenReturn(List.of());
    }

    private Changa changa(Long id, String tipo, EstadoChanga estado) {
        Changa c = new Changa();
        c.setId(id);
        c.setUsuario(usuario(CLIENTE));
        Rubro rubro = new Rubro();
        rubro.setIdRubro(1L);
        rubro.setNombre("Plomería");
        c.setRubro(rubro);
        c.setTipoChanga(tipo);
        c.setEstado(estado);
        c.setTitulo("Arreglar canilla");
        c.setDescripcion("Pierde agua");
        c.setUbicacion("Pocitos");
        c.setFechaCreacion(AHORA.minusDays(4));
        when(changaRepositorio.findById(id)).thenReturn(Optional.of(c));
        return c;
    }

    @Test
    void expiraExpressA24HorasYTradicionalA72() {
        Changa express = changa(10L, "EXPRESS", EstadoChanga.ACTIVA);
        Changa tradicional = changa(11L, "TRADICIONAL", EstadoChanga.ACTIVA);
        when(changaRepositorio.findByEstadoAndTipoChangaIgnoreCaseAndFechaCreacionBefore(
                eq(EstadoChanga.ACTIVA), eq("EXPRESS"), eq(AHORA.minusHours(24)))).thenReturn(List.of(express));
        when(changaRepositorio.findByEstadoAndTipoChangaIgnoreCaseAndFechaCreacionBefore(
                eq(EstadoChanga.ACTIVA), eq("TRADICIONAL"), eq(AHORA.minusHours(72)))).thenReturn(List.of(tradicional));

        assertEquals(2, servicio.expirarChangasVencidas(AHORA));

        assertEquals(EstadoChanga.EXPIRADA, express.getEstado());
        assertEquals(EstadoChanga.EXPIRADA, tradicional.getEstado());
        verify(eventos).publishEvent(new ChangaEstadoCambiadoEvent(10L, EstadoChanga.ACTIVA, EstadoChanga.EXPIRADA));
        verify(eventos).publishEvent(new ChangaExpiradaEvent(10L, CLIENTE, "EXPRESS"));
        verify(eventos).publishEvent(new ChangaExpiradaEvent(11L, CLIENTE, "TRADICIONAL"));
    }

    @Test
    void siNoHayVencidasNoHaceNada() {
        assertEquals(0, servicio.expirarChangasVencidas(AHORA));
        verify(eventos, never()).publishEvent(any());
    }

    @Test
    void elDuenioLaRepublicaYVuelveAActiva() {
        Changa c = changa(10L, "EXPRESS", EstadoChanga.EXPIRADA);
        LocalDateTime publicadaAntes = c.getFechaCreacion();

        DetalleChangaDTO detalle = servicio.republicarChanga(10L, CLIENTE);

        assertEquals(EstadoChanga.ACTIVA, c.getEstado());
        assertEquals("ACTIVA", detalle.getEstado());
        // Fecha de publicación nueva: el plazo vuelve a correr.
        assertTrue(c.getFechaCreacion().isAfter(publicadaAntes));
        verify(eventos).publishEvent(new ChangaPublicadaEvent(10L));
        verify(eventos).publishEvent(new ChangaRepublicadaEvent(10L, CLIENTE));
    }

    @Test
    void otroUsuarioNoLaPuedeRepublicar() {
        Changa c = changa(10L, "EXPRESS", EstadoChanga.EXPIRADA);

        assertThrows(ReglaNegocioException.class, () -> servicio.republicarChanga(10L, OTRO));
        assertEquals(EstadoChanga.EXPIRADA, c.getEstado());
    }

    @Test
    void soloSeRepublicanLasExpiradas() {
        changa(10L, "TRADICIONAL", EstadoChanga.ACTIVA);

        assertThrows(ReglaNegocioException.class, () -> servicio.republicarChanga(10L, CLIENTE));
    }

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario("usuario" + id);
        return u;
    }
}

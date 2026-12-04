package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.context.ApplicationEventPublisher;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.eventos.ChangaAsignadaEvent;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Rol;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.repositorios.CancelacionChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaExpressRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaTradicionalRepositorio;
import com.changaya.changaya_backend.repositorios.PostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;

/** Los cambios de estado de ChangaServicio publican los eventos del contrato. */
class ChangaServicioEventosTest {

    private ChangaRepositorio changaRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private UsuarioRubroRepositorio usuarioRubroRepositorio;
    private ApplicationEventPublisher eventos;
    private ChangaServicio servicio;

    private Usuario cliente;
    private Usuario changuero;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        usuarioRubroRepositorio = mock(UsuarioRubroRepositorio.class);
        eventos = mock(ApplicationEventPublisher.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                usuarioRepositorio,
                mock(RubroRepositorio.class),
                mock(ChangaTradicionalRepositorio.class),
                mock(ChangaExpressRepositorio.class),
                mock(PostulacionRepositorio.class),
                mock(ValoracionServicio.class),
                mock(ChatServicio.class),
                usuarioRubroRepositorio,
                mock(ChatPostulacionServicio.class),
                mock(ImagenServicio.class),
                mock(CancelacionChangaRepositorio.class),
                eventos);

        cliente = usuario(1L);
        changuero = usuario(2L);
        changuero.setRol(new Rol(2L, "CHANGUERO", null));
    }

    @Test
    void iniciarPublicaElCambioDePendienteAEnCurso() {
        Changa changa = changa(10L, "TRADICIONAL", EstadoChanga.PENDIENTE);
        changa.setChangueroAsignado(changuero);
        when(changaRepositorio.findById(10L)).thenReturn(Optional.of(changa));

        servicio.iniciarChanga(10L);

        assertEquals(EstadoChanga.EN_CURSO, changa.getEstado());
        verify(eventos).publishEvent(new ChangaEstadoCambiadoEvent(
                10L, EstadoChanga.PENDIENTE, EstadoChanga.EN_CURSO));
    }

    @Test
    void aceptarExpressPublicaAsignacionYCambioDeEstado() {
        Changa changa = changa(20L, "EXPRESS", EstadoChanga.ACTIVA);
        when(changaRepositorio.findById(20L)).thenReturn(Optional.of(changa));
        when(usuarioRepositorio.findById(2L)).thenReturn(Optional.of(changuero));
        when(usuarioRubroRepositorio.findByIdUsuario_IdUsuario(2L))
                .thenReturn(List.of(new UsuarioRubro(changuero, changa.getRubro())));

        servicio.aceptarChangaExpress(20L, 2L);

        ArgumentCaptor<Object> captor = ArgumentCaptor.forClass(Object.class);
        verify(eventos, org.mockito.Mockito.times(2)).publishEvent(captor.capture());
        assertEquals(new ChangaEstadoCambiadoEvent(20L, EstadoChanga.ACTIVA, EstadoChanga.PENDIENTE),
                captor.getAllValues().get(0));
        assertEquals(new ChangaAsignadaEvent(20L, 1L, 2L), captor.getAllValues().get(1));
    }

    private Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        return u;
    }

    private Changa changa(Long id, String tipo, EstadoChanga estado) {
        Rubro rubro = new Rubro();
        rubro.setIdRubro(5L);
        rubro.setNombre("Plomería");

        Changa c = new Changa();
        c.setId(id);
        c.setUsuario(cliente);
        c.setRubro(rubro);
        c.setTipoChanga(tipo);
        c.setEstado(estado);
        c.setTitulo("Arreglar canilla");
        c.setDescripcion("Pierde agua");
        c.setUbicacion("Pocitos");
        c.setFechaCreacion(LocalDateTime.now());
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
        return c;
    }
}

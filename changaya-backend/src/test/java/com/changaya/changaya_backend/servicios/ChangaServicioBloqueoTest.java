package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.test.util.ReflectionTestUtils;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.ChangaTradicional;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.modelos.Rol;
import com.changaya.changaya_backend.modelos.Rubro;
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

/** RF21: entre usuarios bloqueados no se postula, no se acepta y no se elige. */
class ChangaServicioBloqueoTest {

    private ChangaRepositorio changaRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private UsuarioRubroRepositorio usuarioRubroRepositorio;
    private ChangaTradicionalRepositorio changaTradicionalRepositorio;
    private PostulacionRepositorio postulacionRepositorio;
    private ApplicationEventPublisher eventos;
    private BloqueoServicio bloqueoServicio;
    private ChangaServicio servicio;

    private Usuario cliente;
    private Usuario changuero;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        usuarioRubroRepositorio = mock(UsuarioRubroRepositorio.class);
        changaTradicionalRepositorio = mock(ChangaTradicionalRepositorio.class);
        postulacionRepositorio = mock(PostulacionRepositorio.class);
        eventos = mock(ApplicationEventPublisher.class);
        bloqueoServicio = mock(BloqueoServicio.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                usuarioRepositorio,
                mock(RubroRepositorio.class),
                changaTradicionalRepositorio,
                mock(ChangaExpressRepositorio.class),
                postulacionRepositorio,
                mock(ValoracionServicio.class),
                mock(ChatServicio.class),
                usuarioRubroRepositorio,
                mock(ChatPostulacionServicio.class),
                mock(ImagenServicio.class),
                mock(CancelacionChangaRepositorio.class),
                eventos);
        ReflectionTestUtils.setField(servicio, "bloqueoServicio", bloqueoServicio);

        cliente = usuario(1L);
        changuero = usuario(2L);
        changuero.setRol(new Rol(2L, "CHANGUERO", null));
        when(usuarioRepositorio.findById(2L)).thenReturn(Optional.of(changuero));
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
    }

    private void bloqueados() {
        doThrow(new ReglaNegocioException(BloqueoServicio.MENSAJE_BLOQUEADO))
                .when(bloqueoServicio).verificarNoBloqueados(1L, 2L);
    }

    @Test
    void aceptarExpressEntreBloqueadosSeCortaSinAsignar() {
        Changa changa = changa(20L, "EXPRESS");
        when(changaRepositorio.findById(20L)).thenReturn(Optional.of(changa));
        bloqueados();

        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.aceptarChangaExpress(20L, 2L));

        assertEquals(BloqueoServicio.MENSAJE_BLOQUEADO, e.getMessage());
        assertNull(changa.getChangueroAsignado());
        assertEquals(EstadoChanga.ACTIVA, changa.getEstado());
        verify(eventos, never()).publishEvent(any());
    }

    @Test
    void aceptarExpressSinBloqueoSigueComoSiempre() {
        Changa changa = changa(20L, "EXPRESS");
        when(changaRepositorio.findById(20L)).thenReturn(Optional.of(changa));

        servicio.aceptarChangaExpress(20L, 2L);

        assertEquals(changuero, changa.getChangueroAsignado());
        verify(bloqueoServicio).verificarNoBloqueados(1L, 2L);
    }

    @Test
    void postularseEntreBloqueadosSeCortaSinGuardar() {
        Changa changa = changa(30L, "TRADICIONAL");
        ChangaTradicional tradicional = new ChangaTradicional(changa, LocalDate.now());
        tradicional.setPostulaciones(new ArrayList<>());
        when(changaTradicionalRepositorio.findById(30L)).thenReturn(Optional.of(tradicional));
        bloqueados();

        assertThrows(ReglaNegocioException.class, () -> servicio.postularChangaTradicional(30L, 2L));

        verify(postulacionRepositorio, never()).save(any());
    }

    @Test
    void elegirUnPostulanteBloqueadoSeCortaSinAceptarlo() {
        Changa changa = changa(40L, "TRADICIONAL");
        ChangaTradicional tradicional = new ChangaTradicional(changa, LocalDate.now());
        Postulacion postulacion = new Postulacion(tradicional, changuero, LocalDateTime.now(), "PENDIENTE");
        postulacion.setIdPostulacion(7L);
        when(postulacionRepositorio.findById(7L)).thenReturn(Optional.of(postulacion));
        bloqueados();

        assertThrows(ReglaNegocioException.class, () -> servicio.asignarPostulante(7L));

        assertEquals("PENDIENTE", postulacion.getEstado());
        assertNull(changa.getChangueroAsignado());
        verify(postulacionRepositorio, never()).save(any());
    }

    @Test
    void elChatDeUnaChangaEnMarchaSigueAbiertoAunqueSeBloqueen() {
        Changa changa = changa(50L, "EXPRESS");
        for (EstadoChanga estado : List.of(EstadoChanga.PENDIENTE, EstadoChanga.EN_CURSO,
                EstadoChanga.PENDIENTE_CONFIRMACION)) {
            changa.setEstado(estado);
            assertTrue(ChatServicio.changaEnMarcha(changa), estado.name());
        }
        for (EstadoChanga estado : List.of(EstadoChanga.ACTIVA, EstadoChanga.FINALIZADA,
                EstadoChanga.EXPIRADA)) {
            changa.setEstado(estado);
            assertFalse(ChatServicio.changaEnMarcha(changa), estado.name());
        }
        assertFalse(ChatServicio.changaEnMarcha(null));
    }

    private Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        return u;
    }

    private Changa changa(Long id, String tipo) {
        Rubro rubro = new Rubro();
        rubro.setIdRubro(5L);
        rubro.setNombre("Plomería");
        when(usuarioRubroRepositorio.findByIdUsuario_IdUsuario(2L))
                .thenReturn(List.of(new UsuarioRubro(changuero, rubro)));

        Changa c = new Changa();
        c.setId(id);
        c.setUsuario(cliente);
        c.setRubro(rubro);
        c.setTipoChanga(tipo);
        c.setEstado(EstadoChanga.ACTIVA);
        c.setTitulo("Arreglar canilla");
        c.setDescripcion("Pierde agua");
        c.setUbicacion("Pocitos");
        c.setFechaCreacion(LocalDateTime.now());
        return c;
    }
}

package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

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

/** RF52: solo se toman changas de un rubro que el changuero tiene. */
class ChangaServicioRubroTest {

    private ChangaRepositorio changaRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private ChangaTradicionalRepositorio tradicionalRepositorio;
    private PostulacionRepositorio postulacionRepositorio;
    private UsuarioRubroRepositorio usuarioRubroRepositorio;
    private ChangaServicio servicio;

    private final Rubro plomeria = rubro(1L, "Plomería");
    private final Rubro jardineria = rubro(2L, "Jardinería");
    private Usuario cliente;
    private Usuario changuero;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        tradicionalRepositorio = mock(ChangaTradicionalRepositorio.class);
        postulacionRepositorio = mock(PostulacionRepositorio.class);
        usuarioRubroRepositorio = mock(UsuarioRubroRepositorio.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                usuarioRepositorio,
                mock(RubroRepositorio.class),
                tradicionalRepositorio,
                mock(ChangaExpressRepositorio.class),
                postulacionRepositorio,
                mock(ValoracionServicio.class),
                mock(ChatServicio.class),
                usuarioRubroRepositorio,
                mock(ChatPostulacionServicio.class),
                mock(ImagenServicio.class),
                mock(CancelacionChangaRepositorio.class),
                mock(ApplicationEventPublisher.class));

        cliente = usuario(1L, "CLIENTE");
        changuero = usuario(2L, "CHANGUERO");
        when(usuarioRepositorio.findById(2L)).thenReturn(Optional.of(changuero));
        when(usuarioRubroRepositorio.findByIdUsuario_IdUsuario(2L))
                .thenReturn(List.of(new UsuarioRubro(changuero, plomeria)));
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
    }

    @Test
    void postularseConElRubroFunciona() {
        tradicional(10L, plomeria);

        assertDoesNotThrow(() -> servicio.postularChangaTradicional(10L, 2L));
        verify(postulacionRepositorio).save(any(Postulacion.class));
    }

    @Test
    void postularseSinElRubroSeRechazaConMensaje() {
        tradicional(10L, jardineria);

        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.postularChangaTradicional(10L, 2L));
        assertEquals("Para tomar esta changa tenés que tener el rubro Jardinería en tu perfil.",
                e.getMessage());
        verify(postulacionRepositorio, never()).save(any(Postulacion.class));
    }

    @Test
    void aceptarExpressSinElRubroSeRechaza() {
        Changa changa = changa(20L, "EXPRESS", jardineria);
        when(changaRepositorio.findById(20L)).thenReturn(Optional.of(changa));

        assertThrows(ReglaNegocioException.class, () -> servicio.aceptarChangaExpress(20L, 2L));
        assertEquals(EstadoChanga.ACTIVA, changa.getEstado());
    }

    @Test
    void unClienteNoPuedeTomarChangas() {
        when(usuarioRepositorio.findById(3L)).thenReturn(Optional.of(usuario(3L, "CLIENTE")));
        Changa changa = changa(20L, "EXPRESS", plomeria);
        when(changaRepositorio.findById(20L)).thenReturn(Optional.of(changa));

        assertThrows(ReglaNegocioException.class, () -> servicio.aceptarChangaExpress(20L, 3L));
    }

    private void tradicional(Long id, Rubro rubro) {
        ChangaTradicional ct = new ChangaTradicional(changa(id, "TRADICIONAL", rubro), null);
        ct.setPostulaciones(new ArrayList<>());
        when(tradicionalRepositorio.findById(id)).thenReturn(Optional.of(ct));
    }

    private Changa changa(Long id, String tipo, Rubro rubro) {
        Changa c = new Changa();
        c.setId(id);
        c.setUsuario(cliente);
        c.setRubro(rubro);
        c.setTipoChanga(tipo);
        c.setEstado(EstadoChanga.ACTIVA);
        c.setTitulo("Changa de prueba");
        c.setDescripcion("Descripción");
        c.setUbicacion("Pocitos");
        c.setFechaCreacion(LocalDateTime.now());
        return c;
    }

    private static Usuario usuario(Long id, String rol) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setRol(new Rol(id, rol, null));
        return u;
    }

    private static Rubro rubro(Long id, String nombre) {
        Rubro r = new Rubro();
        r.setIdRubro(id);
        r.setNombre(nombre);
        return r;
    }
}

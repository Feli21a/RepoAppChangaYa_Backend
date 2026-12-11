package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Bloqueo;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.BloqueoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

/** RF21: bloquear, desbloquear y la consulta que usan los otros módulos. */
class BloqueoServicioTest {

    private static final Long YO = 1L;
    private static final Long OTRO = 2L;

    private BloqueoRepositorio repositorio;
    private UsuarioRepositorio usuarios;
    private UsuarioServicio usuarioServicio;
    private BloqueoServicio servicio;

    private Usuario yo;
    private Usuario otro;

    @BeforeEach
    void preparar() {
        repositorio = mock(BloqueoRepositorio.class);
        usuarios = mock(UsuarioRepositorio.class);
        usuarioServicio = mock(UsuarioServicio.class);
        servicio = new BloqueoServicio(repositorio, usuarios, usuarioServicio);

        yo = usuario(YO);
        otro = usuario(OTRO);
        when(usuarios.findById(YO)).thenReturn(Optional.of(yo));
        when(usuarios.findById(OTRO)).thenReturn(Optional.of(otro));
    }

    @Test
    void estaBloqueadoMiraLosDosSentidos() {
        when(repositorio.existeEntre(YO, OTRO)).thenReturn(true);

        assertTrue(servicio.estaBloqueado(YO, OTRO));
    }

    @Test
    void conIdsNulosOElMismoUsuarioNoEstaBloqueado() {
        assertFalse(servicio.estaBloqueado(null, OTRO));
        assertFalse(servicio.estaBloqueado(YO, null));
        assertFalse(servicio.estaBloqueado(YO, YO));
        verifyNoInteractions(repositorio);
    }

    @Test
    void verificarNoBloqueadosTiraElMensajeNeutro() {
        when(repositorio.existeEntre(YO, OTRO)).thenReturn(true);

        ReglaNegocioException e = assertThrows(ReglaNegocioException.class,
                () -> servicio.verificarNoBloqueados(YO, OTRO));
        assertEquals(BloqueoServicio.MENSAJE_BLOQUEADO, e.getMessage());
    }

    @Test
    void bloquearGuardaElPar() {
        servicio.bloquear(YO, OTRO);

        ArgumentCaptor<Bloqueo> guardado = ArgumentCaptor.forClass(Bloqueo.class);
        verify(repositorio).save(guardado.capture());
        assertEquals(yo, guardado.getValue().getBloqueador());
        assertEquals(otro, guardado.getValue().getBloqueado());
    }

    @Test
    void bloquearDosVecesNoDuplica() {
        when(repositorio.existsByBloqueador_IdUsuarioAndBloqueado_IdUsuario(YO, OTRO)).thenReturn(true);

        servicio.bloquear(YO, OTRO);

        verify(repositorio, never()).save(any());
    }

    @Test
    void noSePuedeBloquearASiMismoNiAUnoQueNoExiste() {
        assertThrows(ReglaNegocioException.class, () -> servicio.bloquear(YO, YO));
        assertThrows(ReglaNegocioException.class, () -> servicio.bloquear(YO, 99L));
        verify(repositorio, never()).save(any());
    }

    @Test
    void desbloquearBorraSoloSiExiste() {
        Bloqueo b = new Bloqueo(yo, otro);
        when(repositorio.findByBloqueador_IdUsuarioAndBloqueado_IdUsuario(YO, OTRO)).thenReturn(Optional.of(b));

        servicio.desbloquear(YO, OTRO);
        servicio.desbloquear(YO, 99L);

        verify(repositorio).delete(b);
    }

    @Test
    void listarDevuelveLosBloqueados() {
        UsuarioListaDTO dto = new UsuarioListaDTO(OTRO, "Martín Pérez", "prueba_martin", "Changuero", "url");
        when(repositorio.findByBloqueador_IdUsuarioOrderByFechaBloqueoDesc(YO))
                .thenReturn(List.of(new Bloqueo(yo, otro)));
        when(usuarioServicio.aListaDTO(otro)).thenReturn(dto);

        assertEquals(List.of(dto), servicio.listarBloqueados(YO));
    }

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        return u;
    }
}

package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import com.changaya.changaya_backend.DTOs.NotificacionEnVivoDTO;
import com.changaya.changaya_backend.enums.TipoNotificacion;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Notificacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.NotificacionRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

/** RF26: crear, agrupar, mandar en vivo y marcar como leídas. */
class NotificacionServicioTest {

    private static final Long JUAN = 5L;

    private NotificacionRepositorio repositorio;
    private UsuarioRepositorio usuarios;
    private SimpMessagingTemplate mensajeria;
    private NotificacionServicio servicio;

    @BeforeEach
    void preparar() {
        repositorio = mock(NotificacionRepositorio.class);
        usuarios = mock(UsuarioRepositorio.class);
        mensajeria = mock(SimpMessagingTemplate.class);
        servicio = new NotificacionServicio(repositorio, usuarios, mensajeria);

        Usuario juan = new Usuario();
        juan.setIdUsuario(JUAN);
        when(usuarios.findById(JUAN)).thenReturn(Optional.of(juan));
        when(repositorio.save(any(Notificacion.class))).thenAnswer(i -> {
            Notificacion n = i.getArgument(0);
            if (n.getIdNotificacion() == null) {
                n.setIdNotificacion(100L);
            }
            return n;
        });
        when(repositorio.countByUsuarioDestino_IdUsuarioAndLeidaFalse(JUAN)).thenReturn(3L);
    }

    @Test
    void creaLaNotificacionYLaMandaEnVivoConLaCantidadSinLeer() {
        Notificacion n = servicio.notificar(JUAN, TipoNotificacion.POSTULACION_NUEVA, "Nueva postulación",
                "Lucía se postuló.", 9L);

        assertEquals("POSTULACION_NUEVA", n.getTipo());
        assertEquals(9L, n.getIdChanga());
        assertFalse(n.isLeida());

        ArgumentCaptor<NotificacionEnVivoDTO> enviado = ArgumentCaptor.forClass(NotificacionEnVivoDTO.class);
        verify(mensajeria).convertAndSend(eq("/topic/notificaciones/5"), enviado.capture());
        assertEquals("Nueva postulación", enviado.getValue().notificacion().titulo());
        assertEquals(3L, enviado.getValue().noLeidas());
    }

    @Test
    void conLaMismaReferenciaSinLeerActualizaEnVezDeCrearOtra() {
        Notificacion anterior = new Notificacion();
        anterior.setIdNotificacion(40L);
        anterior.setMensaje("Te escribió.");
        anterior.setFechaCreacion(LocalDateTime.now().minusHours(1));
        when(repositorio.findFirstByUsuarioDestino_IdUsuarioAndReferenciaAndLeidaFalseOrderByIdNotificacionDesc(
                JUAN, "CHAT_CHANGA:12")).thenReturn(Optional.of(anterior));

        Notificacion n = servicio.notificar(JUAN, TipoNotificacion.MENSAJE, "Mensaje de Ana",
                "Te escribió por «Pintar reja».", 9L, "CHAT_CHANGA:12");

        assertSame(anterior, n);
        assertEquals(40L, n.getIdNotificacion());
        assertEquals("Te escribió por «Pintar reja».", n.getMensaje());
        assertTrue(n.getFechaCreacion().isAfter(LocalDateTime.now().minusMinutes(1)));
        verify(usuarios, never()).findById(any());
    }

    @Test
    void sinDestinatarioOUsuarioInexistenteNoHaceNada() {
        assertNull(servicio.notificar(null, TipoNotificacion.MENSAJE, "t", "m", null));
        when(usuarios.findById(77L)).thenReturn(Optional.empty());
        assertNull(servicio.notificar(77L, TipoNotificacion.MENSAJE, "t", "m", null));
        verify(repositorio, never()).save(any());
    }

    @Test
    void siFallaElWebSocketLaNotificacionIgualSeGuarda() {
        doThrow(new RuntimeException("sin broker")).when(mensajeria).convertAndSend(anyString(), any(Object.class));

        Notificacion n = servicio.notificar(JUAN, TipoNotificacion.CHANGA_EXPIRADA, "Venció", "m", 1L);

        assertEquals(100L, n.getIdNotificacion());
        verify(repositorio).save(any(Notificacion.class));
    }

    @Test
    void recortaLosTextosAlLargoDeLaColumna() {
        String largo = "x".repeat(400);
        assertEquals(NotificacionServicio.LARGO_MAXIMO, NotificacionServicio.recortar(largo).length());
        assertEquals("corto", NotificacionServicio.recortar("corto"));
    }

    @Test
    void soloElDestinatarioPuedeMarcarlaComoLeida() {
        when(repositorio.findByIdNotificacionAndUsuarioDestino_IdUsuario(40L, 8L)).thenReturn(Optional.empty());

        assertThrows(ReglaNegocioException.class, () -> servicio.marcarLeida(8L, 40L));
    }

    @Test
    void marcarLeidaLaGuarda() {
        Notificacion n = new Notificacion();
        n.setIdNotificacion(40L);
        n.setTipo("MENSAJE");
        when(repositorio.findByIdNotificacionAndUsuarioDestino_IdUsuario(40L, JUAN)).thenReturn(Optional.of(n));

        assertTrue(servicio.marcarLeida(JUAN, 40L).leida());
        verify(repositorio).save(n);
    }
}

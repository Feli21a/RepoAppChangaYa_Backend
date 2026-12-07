package com.changaya.changaya_backend.servicios;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.MotivoCancelacion;
import com.changaya.changaya_backend.enums.TipoNotificacion;
import com.changaya.changaya_backend.eventos.ChangaAsignadaEvent;
import com.changaya.changaya_backend.eventos.ChangaCanceladaPorChangueroEvent;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.eventos.ChangaExpiradaEvent;
import com.changaya.changaya_backend.eventos.ChangaPublicadaEvent;
import com.changaya.changaya_backend.eventos.MensajeEnviadoEvent;
import com.changaya.changaya_backend.eventos.PostulacionCreadaEvent;
import com.changaya.changaya_backend.eventos.RecordatorioConfirmacionEvent;
import com.changaya.changaya_backend.eventos.ValoracionRecibidaEvent;
import com.changaya.changaya_backend.eventos.ValoracionesHabilitadasEvent;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.modelos.UsuarioRubro;
import com.changaya.changaya_backend.modelos.Valoracion;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChatPostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.ChatRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;
import com.changaya.changaya_backend.repositorios.ValoracionRepositorio;

/** RF26: a quién le llega qué aviso por cada evento del ciclo de la changa. */
class NotificacionEventosListenerTest {

    private static final Long CLIENTE = 1L;
    private static final Long CHANGUERO = 2L;
    private static final Long OTRO_CHANGUERO = 3L;
    private static final Long CHANGA = 10L;

    private NotificacionServicio notificaciones;
    private ChangaRepositorio changas;
    private UsuarioRubroRepositorio usuarioRubros;
    private ValoracionRepositorio valoraciones;
    private ChatRepositorio chats;
    private BloqueoServicio bloqueos;
    private NotificacionEventosListener listener;

    private Usuario cliente;
    private Usuario changuero;
    private Rubro plomero;
    private Changa changa;

    @BeforeEach
    void preparar() {
        notificaciones = mock(NotificacionServicio.class);
        changas = mock(ChangaRepositorio.class);
        UsuarioRepositorio usuarios = mock(UsuarioRepositorio.class);
        usuarioRubros = mock(UsuarioRubroRepositorio.class);
        valoraciones = mock(ValoracionRepositorio.class);
        chats = mock(ChatRepositorio.class);
        bloqueos = mock(BloqueoServicio.class);
        listener = new NotificacionEventosListener(notificaciones, changas, usuarios, usuarioRubros,
                valoraciones, chats, mock(ChatPostulacionRepositorio.class), bloqueos);

        cliente = usuario(CLIENTE, "Valentina");
        changuero = usuario(CHANGUERO, "Martín");
        Usuario otro = usuario(OTRO_CHANGUERO, "Diego");
        for (Usuario u : List.of(cliente, changuero, otro)) {
            when(usuarios.findById(u.getIdUsuario())).thenReturn(Optional.of(u));
        }

        plomero = new Rubro(2L, "Plomero", "");
        changa = new Changa();
        changa.setId(CHANGA);
        changa.setTitulo("Pérdida de agua");
        changa.setTipoChanga("EXPRESS");
        changa.setUsuario(cliente);
        changa.setChangueroAsignado(changuero);
        changa.setRubro(plomero);
        changa.setUbicacion("Pocitos, Montevideo");
        when(changas.findById(CHANGA)).thenReturn(Optional.of(changa));
    }

    @Test
    void postulacionNuevaLeAvisaAlCliente() {
        listener.alPostularse(new PostulacionCreadaEvent(CHANGA, CHANGUERO));

        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.POSTULACION_NUEVA), anyString(),
                eq("Martín se postuló a «Pérdida de agua»."), eq(CHANGA));
    }

    @Test
    void expressAceptadaLeAvisaAlClienteYTradicionalElegidaAlChanguero() {
        listener.alAsignar(new ChangaAsignadaEvent(CHANGA, CLIENTE, CHANGUERO));
        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.CHANGA_ASIGNADA),
                eq("Aceptaron tu changa"), contains("Martín aceptó"), eq(CHANGA));

        changa.setTipoChanga("TRADICIONAL");
        listener.alAsignar(new ChangaAsignadaEvent(CHANGA, CLIENTE, CHANGUERO));
        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.CHANGA_ASIGNADA),
                eq("¡Te eligieron!"), contains("Valentina te eligió"), eq(CHANGA));
    }

    @Test
    void alArrancarLesAvisaALosDos() {
        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.PENDIENTE, EstadoChanga.EN_CURSO));

        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.CHANGA_EN_CURSO), anyString(),
                anyString(), eq(CHANGA));
        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.CHANGA_EN_CURSO), anyString(),
                anyString(), eq(CHANGA));
    }

    @Test
    void finalizacionSolicitadaVaAlClienteYRechazadaAlChanguero() {
        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.EN_CURSO,
                EstadoChanga.PENDIENTE_CONFIRMACION));
        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.FINALIZACION_SOLICITADA), anyString(),
                contains("Martín dio por terminada"), eq(CHANGA));

        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.PENDIENTE_CONFIRMACION,
                EstadoChanga.EN_CURSO));
        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.FINALIZACION_RECHAZADA), anyString(),
                contains("Valentina indicó"), eq(CHANGA));
    }

    @Test
    void losEstadosConEventoPropioNoSeAvisanDosVeces() {
        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.ACTIVA, EstadoChanga.PENDIENTE));
        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.ACTIVA, EstadoChanga.EXPIRADA));
        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.PENDIENTE_CONFIRMACION,
                EstadoChanga.FINALIZADA));
        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.EN_CURSO, EstadoChanga.ACTIVA));

        verifyNoInteractions(notificaciones);
    }

    @Test
    void cancelacionIncluyeElMotivo() {
        listener.alCancelarChanguero(new ChangaCanceladaPorChangueroEvent(CHANGA, CLIENTE, CHANGUERO,
                MotivoCancelacion.PROBLEMA_DE_SALUD));

        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.CHANGA_CANCELADA), anyString(),
                eq("Martín canceló «Pérdida de agua»: tengo un problema de salud. Volvió a estar publicada."),
                eq(CHANGA));
    }

    @Test
    void expiradaYRecordatorioVanAlCliente() {
        listener.alExpirar(new ChangaExpiradaEvent(CHANGA, CLIENTE, "EXPRESS"));
        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.CHANGA_EXPIRADA), anyString(),
                contains("re-publicarla"), eq(CHANGA));

        listener.alRecordarConfirmacion(new RecordatorioConfirmacionEvent(CHANGA, CLIENTE, CHANGUERO,
                LocalDateTime.of(2026, 12, 8, 14, 5)));
        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.CONFIRMACION_RECORDATORIO), anyString(),
                contains("antes del 08/12 a las 14:05"), eq(CHANGA));
    }

    @Test
    void valoracionesHabilitadasLeAvisaACadaUnoQueValoreAlOtro() {
        listener.alHabilitarValoraciones(new ValoracionesHabilitadasEvent(CHANGA, CLIENTE, CHANGUERO));

        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.VALORACION_PENDIENTE),
                eq("Valorá a Martín"), anyString(), eq(CHANGA));
        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.VALORACION_PENDIENTE),
                eq("Valorá a Valentina"), anyString(), eq(CHANGA));
    }

    @Test
    void valoracionRecibidaMuestraElPuntaje() {
        Valoracion v = new Valoracion();
        v.setIdValoracion(30L);
        v.setEmisor(cliente);
        v.setPuntuacion(5);
        v.setChanga(changa);
        when(valoraciones.findById(30L)).thenReturn(Optional.of(v));

        listener.alRecibirValoracion(new ValoracionRecibidaEvent(30L, CHANGUERO));

        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.VALORACION_RECIBIDA), anyString(),
                eq("Valentina te dio 5 ★ por «Pérdida de agua»."), eq(CHANGA));
    }

    @Test
    void mensajeUsaUnaReferenciaPorChat() {
        Chat chat = mock(Chat.class);
        when(chat.getChanga()).thenReturn(changa);
        when(chats.findById(12L)).thenReturn(Optional.of(chat));

        listener.alEnviarMensaje(new MensajeEnviadoEvent(12L, CLIENTE, CHANGUERO, MensajeEnviadoEvent.CHAT_CHANGA));

        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.MENSAJE), eq("Mensaje de Valentina"),
                eq("Te escribió por «Pérdida de agua»."), eq(CHANGA), eq("CHAT_CHANGA:12"));
    }

    @Test
    void changaNuevaLeAvisaALosChanguerosDelRubroMenosAQuienLaPublico() {
        Usuario clienteTambienPlomero = cliente;
        when(usuarioRubros.findByIdRubro(plomero)).thenReturn(List.of(
                new UsuarioRubro(changuero, plomero),
                new UsuarioRubro(usuario(OTRO_CHANGUERO, "Diego"), plomero),
                new UsuarioRubro(clienteTambienPlomero, plomero)));

        listener.alPublicar(new ChangaPublicadaEvent(CHANGA));

        verify(notificaciones).notificar(eq(CHANGUERO), eq(TipoNotificacion.CHANGA_NUEVA), eq("Nueva changa de Plomero"),
                eq("«Pérdida de agua» en Pocitos, Montevideo."), eq(CHANGA));
        verify(notificaciones).notificar(eq(OTRO_CHANGUERO), eq(TipoNotificacion.CHANGA_NUEVA), anyString(),
                anyString(), eq(CHANGA));
        verify(notificaciones, never()).notificar(eq(CLIENTE), any(), anyString(), anyString(), anyLong());
    }

    @Test
    void siLaChangaNoExisteNoRompe() {
        listener.alPostularse(new PostulacionCreadaEvent(999L, CHANGUERO));

        verify(notificaciones, never()).notificar(any(), any(), any(), any(), any());
        verify(notificaciones, never()).notificar(any(), any(), any(), any(), isNull(), any());
    }

    // ---------- RF21: bloqueos ----------

    @Test
    void entreBloqueadosNoSeAvisaPostulacionNiMensaje() {
        when(bloqueos.estaBloqueado(CLIENTE, CHANGUERO)).thenReturn(true);
        when(bloqueos.estaBloqueado(CHANGUERO, CLIENTE)).thenReturn(true);
        Chat chat = mock(Chat.class);
        when(chat.getChanga()).thenReturn(changa);
        when(chats.findById(12L)).thenReturn(Optional.of(chat));

        listener.alPostularse(new PostulacionCreadaEvent(CHANGA, CHANGUERO));
        listener.alEnviarMensaje(new MensajeEnviadoEvent(12L, CLIENTE, CHANGUERO, MensajeEnviadoEvent.CHAT_CHANGA));

        verifyNoInteractions(notificaciones);
    }

    @Test
    void changaNuevaNoLeLlegaAUnChangueroBloqueadoConQuienPublica() {
        when(usuarioRubros.findByIdRubro(plomero)).thenReturn(List.of(
                new UsuarioRubro(changuero, plomero),
                new UsuarioRubro(usuario(OTRO_CHANGUERO, "Diego"), plomero)));
        when(bloqueos.estaBloqueado(CHANGUERO, CLIENTE)).thenReturn(true);

        listener.alPublicar(new ChangaPublicadaEvent(CHANGA));

        verify(notificaciones, never()).notificar(eq(CHANGUERO), any(), anyString(), anyString(), anyLong());
        verify(notificaciones).notificar(eq(OTRO_CHANGUERO), eq(TipoNotificacion.CHANGA_NUEVA), anyString(),
                anyString(), eq(CHANGA));
    }

    @Test
    void unaChangaYaAsignadaSeSigueAvisandoAunqueSeBloqueen() {
        when(bloqueos.estaBloqueado(any(), any())).thenReturn(true);

        listener.alCambiarEstado(new ChangaEstadoCambiadoEvent(CHANGA, EstadoChanga.PENDIENTE, EstadoChanga.EN_CURSO));

        verify(notificaciones).notificar(eq(CLIENTE), eq(TipoNotificacion.CHANGA_EN_CURSO), anyString(),
                anyString(), eq(CHANGA));
    }

    private static Usuario usuario(Long id, String nombre) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombre(nombre);
        return u;
    }
}

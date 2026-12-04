package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.mock.web.MockMultipartFile;

import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Imagen;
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

/** RF35: el changuero la da por terminada con evidencia y el cliente confirma. */
class ChangaServicioFinalizacionTest {

    private static final Long CLIENTE = 1L;
    private static final Long CHANGUERO = 2L;

    private ChangaRepositorio changaRepositorio;
    private ImagenServicio imagenServicio;
    private ChatServicio chatServicio;
    private ApplicationEventPublisher eventos;
    private ChangaServicio servicio;
    private Changa changa;

    private final MockMultipartFile foto =
            new MockMultipartFile("evidencia", "trabajo.jpg", "image/jpeg", new byte[] {1, 2, 3});

    @BeforeEach
    void preparar() throws Exception {
        changaRepositorio = mock(ChangaRepositorio.class);
        imagenServicio = mock(ImagenServicio.class);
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
                imagenServicio,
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
        changa.setEstado(EstadoChanga.EN_CURSO);
        changa.setTitulo("Arreglar canilla");
        changa.setDescripcion("Pierde agua");
        changa.setUbicacion("Pocitos");
        changa.setFechaCreacion(LocalDateTime.now());

        when(changaRepositorio.findById(10L)).thenReturn(Optional.of(changa));
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));

        Imagen imagen = new Imagen();
        imagen.setUrl("https://res.cloudinary.com/demo/evidencia.jpg");
        imagen.setTipo(TipoImagen.EVIDENCIA);
        when(imagenServicio.subirImagenEvidencia(any(Usuario.class), any(), any())).thenReturn(imagen);
    }

    @Test
    void elChangueroLaDaPorTerminadaConFoto() {
        DetalleChangaDTO detalle = servicio.solicitarFinalizacion(10L, CHANGUERO, foto, " Quedó perfecta ");

        assertEquals(EstadoChanga.PENDIENTE_CONFIRMACION, changa.getEstado());
        assertNotNull(changa.getFechaSolicitudFinalizacion());
        assertEquals("PENDIENTE_CONFIRMACION", detalle.getEstado());
        assertEquals("https://res.cloudinary.com/demo/evidencia.jpg", detalle.getUrlEvidencia());
        assertEquals("Quedó perfecta", detalle.getComentarioFinalizacion());
        verify(eventos).publishEvent(new ChangaEstadoCambiadoEvent(
                10L, EstadoChanga.EN_CURSO, EstadoChanga.PENDIENTE_CONFIRMACION));
    }

    @Test
    void elClienteNoPuedeDarlaPorTerminada() {
        assertThrows(ReglaNegocioException.class,
                () -> servicio.solicitarFinalizacion(10L, CLIENTE, foto, null));
        assertEquals(EstadoChanga.EN_CURSO, changa.getEstado());
    }

    @Test
    void sinFotoNoSePuede() throws Exception {
        MockMultipartFile vacia = new MockMultipartFile("evidencia", new byte[0]);
        assertThrows(ReglaNegocioException.class,
                () -> servicio.solicitarFinalizacion(10L, CHANGUERO, vacia, null));
        verify(imagenServicio, never()).subirImagenEvidencia(any(), any(), any());
    }

    @Test
    void elClienteConfirmaYQuedaFinalizada() {
        changa.setEstado(EstadoChanga.PENDIENTE_CONFIRMACION);

        servicio.confirmarFinalizacion(10L, CLIENTE);

        assertEquals(EstadoChanga.FINALIZADA, changa.getEstado());
        assertNotNull(changa.getFechaFinalizacion());
        verify(chatServicio).deshabilitarChatPorChanga(eq(10L));
    }

    @Test
    void elChangueroNoPuedeConfirmarSuPropiaFinalizacion() {
        changa.setEstado(EstadoChanga.PENDIENTE_CONFIRMACION);

        assertThrows(ReglaNegocioException.class, () -> servicio.confirmarFinalizacion(10L, CHANGUERO));
        assertEquals(EstadoChanga.PENDIENTE_CONFIRMACION, changa.getEstado());
    }

    @Test
    void noSeConfirmaSiElChangueroNoLaTermino() {
        assertThrows(ReglaNegocioException.class, () -> servicio.confirmarFinalizacion(10L, CLIENTE));
    }

    @Test
    void elClienteRechazaYVuelveAEnCurso() {
        servicio.solicitarFinalizacion(10L, CHANGUERO, foto, "Listo");

        servicio.rechazarFinalizacion(10L, CLIENTE);

        assertEquals(EstadoChanga.EN_CURSO, changa.getEstado());
        assertNull(changa.getImagenEvidencia());
        assertNull(changa.getFechaSolicitudFinalizacion());
    }

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario("usuario" + id);
        return u;
    }
}

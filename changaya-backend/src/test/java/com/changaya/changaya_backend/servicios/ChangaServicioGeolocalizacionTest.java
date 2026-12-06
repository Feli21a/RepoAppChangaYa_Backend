package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationEventPublisher;

import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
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
import com.changaya.changaya_backend.utiles.GeoUtil;

/** RF28: orden por cercanía y ubicación exacta oculta hasta la asignación. */
class ChangaServicioGeolocalizacionTest {

    private static final Long CLIENTE = 1L;
    private static final Long CHANGUERO = 2L;
    private static final Long OTRO = 3L;
    // Punto desde el que se mira.
    private static final double[] YO = { -34.9145, -56.1505 };

    private ChangaRepositorio changaRepositorio;
    private UsuarioRepositorio usuarioRepositorio;
    private ChangaServicio servicio;

    @BeforeEach
    void preparar() {
        changaRepositorio = mock(ChangaRepositorio.class);
        usuarioRepositorio = mock(UsuarioRepositorio.class);
        servicio = new ChangaServicio(
                changaRepositorio,
                usuarioRepositorio,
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
                mock(ApplicationEventPublisher.class));
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(i -> i.getArgument(0));
    }

    private static Usuario usuario(Long id) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombreUsuario("usuario" + id);
        return u;
    }

    private Changa changa(Long id, Double lat, Double lon) {
        Changa c = new Changa();
        c.setId(id);
        c.setUsuario(usuario(CLIENTE));
        Rubro rubro = new Rubro();
        rubro.setIdRubro(1L);
        rubro.setNombre("Plomería");
        c.setRubro(rubro);
        c.setTipoChanga("EXPRESS");
        c.setEstado(EstadoChanga.ACTIVA);
        c.setTitulo("Changa " + id);
        c.setDescripcion("-");
        c.setUbicacion("Pocitos");
        c.setFechaCreacion(LocalDateTime.of(2026, 12, 1, 10, 0));
        c.setLatitud(lat);
        c.setLongitud(lon);
        when(changaRepositorio.findById(id)).thenReturn(Optional.of(c));
        return c;
    }

    private void explorarDevuelve(Changa... changas) {
        when(changaRepositorio
                .findDistinctByEstadoInAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
                        anyList(), anyString(), anyString()))
                .thenReturn(List.of(changas));
    }

    @Test
    void explorarOrdenaPorCercaniaYDejaAlFinalLasSinUbicacion() {
        Changa lejos = changa(10L, -34.8833, -56.0500);   // ~10 km
        Changa sinUbicacion = changa(11L, null, null);
        Changa cerca = changa(12L, -34.9058, -56.1913);   // ~3,8 km
        explorarDevuelve(lejos, sinUbicacion, cerca);

        List<ChangaResumenDTO> lista = servicio.listarChangasParaExploracion(null, null, YO);

        assertEquals(List.of(12L, 10L, 11L), lista.stream().map(ChangaResumenDTO::getIdChanga).toList());
        assertEquals(3.9, lista.get(0).getDistanciaKm(), 0.2);
        assertNull(lista.get(2).getDistanciaKm());
    }

    @Test
    void filtraPorVariosRubros() {
        Changa plomeria = changa(10L, null, null);
        Changa jardineria = changa(11L, null, null);
        jardineria.getRubro().setNombre("Jardinería");
        Changa pintura = changa(12L, null, null);
        pintura.getRubro().setNombre("Pintura");
        explorarDevuelve(plomeria, jardineria, pintura);

        List<ChangaResumenDTO> lista = servicio.listarChangasParaExploracion(
                null, List.of("plomería", "Pintura"), null, null);
        assertEquals(List.of(10L, 12L), lista.stream().map(ChangaResumenDTO::getIdChanga).toList());

        // Sin lista: no filtra.
        assertEquals(3, servicio.listarChangasParaExploracion(null, List.of(), null, null).size());
    }

    @Test
    void sinPuntoDeReferenciaQuedaElOrdenDeSiempre() {
        explorarDevuelve(changa(10L, -34.8833, -56.0500), changa(12L, -34.9058, -56.1913));

        List<ChangaResumenDTO> lista = servicio.listarChangasParaExploracion(null, null, null);

        assertEquals(List.of(10L, 12L), lista.stream().map(ChangaResumenDTO::getIdChanga).toList());
        assertNull(lista.get(0).getDistanciaKm());
    }

    @Test
    void enLosListadosLaUbicacionVaAproximada() {
        explorarDevuelve(changa(10L, -34.91234, -56.15678));

        ChangaResumenDTO resumen = servicio.listarChangasParaExploracion(null, null, YO).get(0);

        assertEquals(GeoUtil.aproximar(-34.91234), resumen.getLatitudAproximada());
        assertEquals(GeoUtil.aproximar(-56.15678), resumen.getLongitudAproximada());
    }

    @Test
    void elDetalleLeOcultaLaExactaAQuienNoParticipa() {
        changa(10L, -34.91234, -56.15678);

        for (Long quien : new Long[] { OTRO, null }) {
            DetalleChangaDTO detalle = servicio.obtenerDetalleChangaPara(10L, quien, YO);
            assertFalse(detalle.isUbicacionExacta());
            assertEquals(GeoUtil.aproximar(-34.91234), detalle.getLatitud());
            assertNotNull(detalle.getDistanciaKm());
        }
    }

    @Test
    void elClienteYElChangueroAsignadoVenLaExacta() {
        Changa c = changa(10L, -34.91234, -56.15678);
        c.setChangueroAsignado(usuario(CHANGUERO));
        c.setEstado(EstadoChanga.EN_CURSO);

        for (Long quien : new Long[] { CLIENTE, CHANGUERO }) {
            DetalleChangaDTO detalle = servicio.obtenerDetalleChangaPara(10L, quien, null);
            assertTrue(detalle.isUbicacionExacta());
            assertEquals(-34.91234, detalle.getLatitud());
            assertEquals(-56.15678, detalle.getLongitud());
        }
    }

    @Test
    void puntoDeReferenciaPrefiereElGpsYSiNoLaUltimaGuardada() {
        Usuario u = usuario(OTRO);
        u.setLatitud(-34.90);
        u.setLongitud(-56.17);
        when(usuarioRepositorio.findById(OTRO)).thenReturn(Optional.of(u));

        assertArrayEquals(YO, servicio.puntoDeReferencia(YO[0], YO[1], OTRO));
        assertArrayEquals(new double[] { -34.90, -56.17 }, servicio.puntoDeReferencia(null, null, OTRO));
        assertNull(servicio.puntoDeReferencia(null, null, null));
    }

    @Test
    void alEditarSinCoordenadasSeConservanYConCoordenadasInvalidasSeRechaza() {
        Changa c = changa(10L, -34.91, -56.15);
        RegistroChangaDTO dto = new RegistroChangaDTO();
        dto.setIdUsuario(CLIENTE);
        dto.setTitulo("Otro título");

        servicio.editarChanga(10L, dto);
        assertEquals(-34.91, c.getLatitud());

        dto.setLatitud(-34.92);
        dto.setLongitud(-56.16);
        servicio.editarChanga(10L, dto);
        assertEquals(-34.92, c.getLatitud());

        dto.setLatitud(120.0);
        assertThrows(ReglaNegocioException.class, () -> servicio.editarChanga(10L, dto));
    }
}

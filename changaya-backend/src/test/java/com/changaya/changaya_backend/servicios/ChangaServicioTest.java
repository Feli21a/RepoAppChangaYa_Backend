package com.changaya.changaya_backend.servicios;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.ChangaExpress;
import com.changaya.changaya_backend.modelos.ChangaTradicional;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChangaExpressRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChangaTradicionalRepositorio;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
@DisplayName("ChangaServicio - Tests unitarios")
class ChangaServicioTest {

    @Mock private ChangaRepositorio changaRepositorio;
    @Mock private UsuarioRepositorio usuarioRepositorio;
    @Mock private RubroRepositorio rubroRepositorio;
    @Mock private ChangaTradicionalRepositorio changaTradicionalRepositorio;
    @Mock private ChangaExpressRepositorio changaExpressRepositorio;

    @InjectMocks
    private ChangaServicio changaServicio;

    // ====== Helpers ======
    private Usuario usuario(Long id, String nombreUsuario) {
        Usuario u = new Usuario();
        u.setIdUsuario(id);
        u.setNombre("Juan");
        u.setApellido("Pérez");
        u.setNombreUsuario(nombreUsuario);
        u.setEmail("juan@test.com");
        u.setFechaNacimiento(LocalDate.now().minusYears(25));
        return u;
    }

    private Rubro rubro(Long id, String nombre) {
        Rubro r = new Rubro();
        r.setIdRubro(id);
        r.setNombre(nombre);
        return r;
    }

    private Changa changa(Long id, Usuario u, Rubro r) {
        Changa c = new Changa();
        c.setId(id); // tu entidad tiene setId(Long) que escribe idChanga
        c.setUsuario(u);
        c.setRubro(r);
        c.setTitulo("Pintar dormitorio");
        c.setDescripcion("Necesito pintar un dormitorio de 3x3");
        c.setUbicacion("Maldonado");
        c.setPresupuesto(new BigDecimal("1500.00"));
        c.setTipoChanga("TRADICIONAL");
        c.setEstado("ACTIVA");
        c.setFechaCreacion(LocalDateTime.now().minusDays(1));
        return c;
    }

    @BeforeEach
    void mockChangaSaveAssignsId() {
        when(changaRepositorio.save(any(Changa.class))).thenAnswer(inv -> {
            Changa c = inv.getArgument(0);
            if (c.getIdChanga() == null) {
                c.setId(100L); // asigna ID usando el setter real
            }
            return c;
        });
    }
  
    // =========================
    // crearChangaDesdeDTO(...)
    // =========================
    @Nested
    @DisplayName("crearChangaDesdeDTO")
    class CrearChangaDesdeDTOTests {

        @Test
        @DisplayName("Crea TRADICIONAL -> guarda Changa y ChangaTradicional")
        void crear_tradicional_ok() {
            RegistroChangaDTO dto = mock(RegistroChangaDTO.class);
            when(dto.getIdUsuario()).thenReturn(10L);
            when(dto.getIdRubro()).thenReturn(5L);
            when(dto.getTipoChanga()).thenReturn("TRADICIONAL");
            when(dto.getTitulo()).thenReturn("Pintar");
            when(dto.getDescripcion()).thenReturn("Desc");
            when(dto.getUbicacion()).thenReturn("UY");
            when(dto.getObservaciones()).thenReturn("Obs");
            when(dto.getPresupuesto()).thenReturn(new BigDecimal("1000"));
            when(dto.getEstado()).thenReturn("ACTIVA");
            when(dto.getFechaRealizacion()).thenReturn(null);

            when(usuarioRepositorio.findById(10L)).thenReturn(Optional.of(usuario(10L, "juanp")));
            when(rubroRepositorio.findById(5L)).thenReturn(Optional.of(rubro(5L, "Pintura")));

            changaServicio.crearChangaDesdeDTO(dto);

            verify(changaRepositorio).save(any(Changa.class));
            ArgumentCaptor<ChangaTradicional> cap = ArgumentCaptor.forClass(ChangaTradicional.class);
            verify(changaTradicionalRepositorio).save(cap.capture());
            verify(changaExpressRepositorio, never()).save(any());

            assertNotNull(cap.getValue().getChanga());
            assertEquals(100L, cap.getValue().getChanga().getIdChanga());
        }

        @Test
        @DisplayName("Crea EXPRESS -> requiere fecha; guarda Changa y ChangaExpress con fechaRealizacion")
        void crear_express_ok_conFecha() {
            LocalDateTime fecha = LocalDateTime.now().plusDays(2);

            RegistroChangaDTO dto = mock(RegistroChangaDTO.class);
            when(dto.getIdUsuario()).thenReturn(11L);
            when(dto.getIdRubro()).thenReturn(6L);
            when(dto.getTipoChanga()).thenReturn("EXPRESS");
            when(dto.getTitulo()).thenReturn("Plomería");
            when(dto.getDescripcion()).thenReturn("Cambiar cuerito");
            when(dto.getUbicacion()).thenReturn("UY");
            when(dto.getPresupuesto()).thenReturn(new BigDecimal("700"));
            when(dto.getEstado()).thenReturn("ACTIVA");
            when(dto.getFechaRealizacion()).thenReturn(fecha);

            when(usuarioRepositorio.findById(11L)).thenReturn(Optional.of(usuario(11L, "sofiq")));
            when(rubroRepositorio.findById(6L)).thenReturn(Optional.of(rubro(6L, "Plomería")));

            changaServicio.crearChangaDesdeDTO(dto);

            verify(changaRepositorio).save(any(Changa.class));
            ArgumentCaptor<ChangaExpress> cap = ArgumentCaptor.forClass(ChangaExpress.class);
            verify(changaExpressRepositorio).save(cap.capture());
            verify(changaTradicionalRepositorio, never()).save(any());

            assertEquals(fecha, cap.getValue().getFechaRealizacion());
        }

        @Test
        @DisplayName("EXPRESS sin fecha -> lanza excepción y NO guarda express")
        void crear_express_sinFecha_falla() {
            RegistroChangaDTO dto = mock(RegistroChangaDTO.class);
            when(dto.getIdUsuario()).thenReturn(12L);
            when(dto.getIdRubro()).thenReturn(7L);
            when(dto.getTipoChanga()).thenReturn("EXPRESS");
            when(dto.getTitulo()).thenReturn("Electricidad");
            when(dto.getDescripcion()).thenReturn("Cambiar toma");
            when(dto.getUbicacion()).thenReturn("UY");
            when(dto.getPresupuesto()).thenReturn(new BigDecimal("900"));
            when(dto.getEstado()).thenReturn("ACTIVA");
            when(dto.getFechaRealizacion()).thenReturn(null);

            when(usuarioRepositorio.findById(12L)).thenReturn(Optional.of(usuario(12L, "elec")));
            when(rubroRepositorio.findById(7L)).thenReturn(Optional.of(rubro(7L, "Electricidad")));

            RuntimeException ex = assertThrows(RuntimeException.class,
                () -> changaServicio.crearChangaDesdeDTO(dto));
            assertTrue(ex.getMessage().contains("fecha de realización"));

            verify(changaRepositorio).save(any(Changa.class));
            verify(changaExpressRepositorio, never()).save(any());
        }

        @Test
        @DisplayName("Tipo inválido -> lanza excepción")
        void crear_tipoInvalido_falla() {
            RegistroChangaDTO dto = mock(RegistroChangaDTO.class);
            when(dto.getIdUsuario()).thenReturn(13L);
            when(dto.getIdRubro()).thenReturn(8L);
            when(dto.getTipoChanga()).thenReturn("DESCONOCIDO");

            when(usuarioRepositorio.findById(13L)).thenReturn(Optional.of(usuario(13L, "x")));
            when(rubroRepositorio.findById(8L)).thenReturn(Optional.of(rubro(8L, "Otro")));

            RuntimeException ex = assertThrows(RuntimeException.class,
                () -> changaServicio.crearChangaDesdeDTO(dto));
            assertTrue(ex.getMessage().contains("Tipo de changa no válido"));
        }

        @Test
        @DisplayName("Usuario no encontrado -> lanza excepción")
        void crear_usuarioNoEncontrado() {
            RegistroChangaDTO dto = mock(RegistroChangaDTO.class);
            when(dto.getIdUsuario()).thenReturn(99L);
            when(usuarioRepositorio.findById(99L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                () -> changaServicio.crearChangaDesdeDTO(dto));
            assertTrue(ex.getMessage().contains("Usuario no encontrado"));
        }

        @Test
        @DisplayName("Rubro no encontrado -> lanza excepción")
        void crear_rubroNoEncontrado() {
            RegistroChangaDTO dto = mock(RegistroChangaDTO.class);
            when(dto.getIdUsuario()).thenReturn(10L);
            when(dto.getIdRubro()).thenReturn(999L);
            when(usuarioRepositorio.findById(10L)).thenReturn(Optional.of(usuario(10L, "juanp")));
            when(rubroRepositorio.findById(999L)).thenReturn(Optional.empty());

            RuntimeException ex = assertThrows(RuntimeException.class,
                () -> changaServicio.crearChangaDesdeDTO(dto));
            assertTrue(ex.getMessage().contains("Rubro no encontrado"));
        }
    }

    // =========================
    // listarChangasParaExploracion(...)
    // =========================
    @Nested
    @DisplayName("listarChangasParaExploracion")
    class ListarChangasParaExploracionTests {

        @Test
        @DisplayName("Sin filtros -> usa consulta por estado y mapea DTOs")
        void sinFiltros_ok() {
            Usuario u = usuario(1L, "juanp");
            Rubro r = rubro(1L, "Pintura");
            Changa c1 = changa(1L, u, r);
            when(changaRepositorio.findDistinctByEstadoOrderByTipoChangaAscFechaCreacionDesc("ACTIVA"))
                .thenReturn(List.of(c1));

            List<ChangaResumenDTO> out = changaServicio.listarChangasParaExploracion(null, null);

            verify(changaRepositorio).findDistinctByEstadoOrderByTipoChangaAscFechaCreacionDesc("ACTIVA");
            assertEquals(1, out.size());
            assertEquals(1L, out.get(0).getIdChanga());
            assertEquals("juanp", out.get(0).getCreadorChanga());
            assertEquals("Pintura", out.get(0).getRubro());
        }

        @Test
        @DisplayName("Con filtros -> usa consulta con 'Containing' y mapea DTOs")
        void conFiltros_ok() {
            Usuario u = usuario(2L, "sofiq");
            Rubro r = rubro(2L, "Plomería");
            Changa c1 = changa(2L, u, r);
            c1.setTipoChanga("EXPRESS");

            when(changaRepositorio
                .findDistinctByEstadoAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
                    eq("ACTIVA"), eq("Plom"), eq("EXP")))
                .thenReturn(List.of(c1));

            List<ChangaResumenDTO> out = changaServicio.listarChangasParaExploracion("Plom", "EXP");

            verify(changaRepositorio)
                .findDistinctByEstadoAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
                    "ACTIVA", "Plom", "EXP");
            assertEquals(1, out.size());
            assertEquals("EXPRESS", out.get(0).getTipoChanga());
            assertEquals("Plomería", out.get(0).getRubro());
        }
    }
    
    @Nested
    @DisplayName("listarChangasPorUsuario")
    class ListarChangasPorUsuarioTests {

        @Test
        @DisplayName("Mapea correctamente a ResumenDTO")
        void listarPorUsuario_ok() {
            Usuario u = usuario(20L, "juanp");
            Rubro r = rubro(5L, "Pintura");
            Changa c = changa(200L, u, r);

            when(changaRepositorio.findByUsuarioIdUsuario(20L)).thenReturn(List.of(c));

            List<ChangaResumenDTO> out = changaServicio.listarChangasPorUsuario(20L);

            verify(changaRepositorio).findByUsuarioIdUsuario(20L);
            assertEquals(1, out.size());
            assertEquals(200L, out.get(0).getIdChanga());
            assertEquals("juanp", out.get(0).getCreadorChanga());
        }
    }

    // =========================
    // listarTodasChangas(...)
    // =========================
    @Nested
    @DisplayName("listarTodasChangas")
    class ListarTodasChangasTests {

        @Test
        @DisplayName("Devuelve todas mapeadas a ResumenDTO")
        void listarTodas_ok() {
            Usuario u = usuario(21L, "ana");
            Rubro r = rubro(6L, "Limpieza");
            Changa c1 = changa(300L, u, r);

            when(changaRepositorio.findAll()).thenReturn(List.of(c1));

            List<ChangaResumenDTO> out = changaServicio.listarTodasChangas();

            verify(changaRepositorio).findAll();
            assertEquals(1, out.size());
            assertEquals(300L, out.get(0).getIdChanga());
            assertEquals("Limpieza", out.get(0).getRubro());
        }
    }
}

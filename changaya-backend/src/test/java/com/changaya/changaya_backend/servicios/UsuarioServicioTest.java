package com.changaya.changaya_backend.servicios;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.DTOs.UsuarioPerfilDTO;
import com.changaya.changaya_backend.enums.TipoImagen;
import com.changaya.changaya_backend.modelos.Imagen;
import com.changaya.changaya_backend.modelos.PerfilPublico;
import com.changaya.changaya_backend.modelos.Rol;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ImagenRepositorio;
import com.changaya.changaya_backend.repositorios.PerfilPublicoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@DisplayName("UsuarioServicio - Tests unitarios")
@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class UsuarioServicioTest {

    @InjectMocks
    private UsuarioServicio usuarioServicio;

    @Mock private UsuarioRepositorio usuarioRepositorio;
    @Mock private PerfilPublicoRepositorio perfilPublicoRepositorio;
    @Mock private ImagenRepositorio imagenRepositorio;
    @Mock private PasswordEncoder passwordEncoder;

    // ==== Helpers comunes ====
    private Usuario mockUsuario(Long id, String email, String nombre, String apellido, String nombreUsuario,
                                LocalDate fechaNacimiento, String descripcion, String rolNombre,
                                Boolean verificado, String pais, String hashContrasena) {
        Usuario u = mock(Usuario.class);
        Rol rol = mock(Rol.class);
        when(rol.getNombre()).thenReturn(rolNombre);

        when(u.getIdUsuario()).thenReturn(id);
        when(u.getEmail()).thenReturn(email);
        when(u.getNombre()).thenReturn(nombre);
        when(u.getApellido()).thenReturn(apellido);
        when(u.getNombreUsuario()).thenReturn(nombreUsuario);
        when(u.getFechaNacimiento()).thenReturn(fechaNacimiento);
        when(u.getDescripcionPerfil()).thenReturn(descripcion);
        when(u.getRol()).thenReturn(rol);
        when(u.getVerificado()).thenReturn(verificado);
        when(u.getPais()).thenReturn(pais);
        when(u.getContrasena()).thenReturn(hashContrasena);

        // permitir que servicio intente setear descripcion y contraseña
        doAnswer(inv -> {
            String d = inv.getArgument(0, String.class);
            when(u.getDescripcionPerfil()).thenReturn(d);
            return null;
        }).when(u).setDescripcionPerfil(anyString());

        doAnswer(inv -> {
            String c = inv.getArgument(0, String.class);
            when(u.getContrasena()).thenReturn(c);
            return null;
        }).when(u).setContrasena(anyString());

        return u;
    }

    // Helper de imagen SIN mocks (instancia real para evitar unfinished stubbing)
    private Imagen img(String url) {
        Imagen i = new Imagen();
        i.setUrl(url);
        return i;
    }

    @Nested
    @DisplayName("obtenerPerfilPorEmail")
    class ObtenerPerfilPorEmailTests {

        @Test
        @DisplayName("Devuelve DTO completo y autocompleta descripción si está vacía; guarda usuario")
        void perfil_ok_autocompletaDescripcion_y_guarda() {
            // Arrange
            Long id = 10L;
            Usuario usuario = mockUsuario(
                id,
                "user@test.com",
                "Juan",
                "Pérez",
                "juanp",
                LocalDate.now().minusYears(25),
                "",                        // descripción vacía -> se autocompleta
                "CHANGUERO",               // tipo changuero
                true,
                "Uruguay",
                "$2a$hash"
            );

            when(usuarioRepositorio.findByEmail("user@test.com"))
                    .thenReturn(Optional.of(usuario));

            // Perfil público con rubros
            PerfilPublico perfil = mock(PerfilPublico.class);
            when(perfil.getRubros()).thenReturn("Plomería,Electricidad");
            when(perfilPublicoRepositorio.findByUsuarioIdUsuario(id))
                    .thenReturn(Optional.of(perfil));

            // Imagen de perfil
            when(imagenRepositorio.findByUsuarioIdUsuarioAndTipo(id, TipoImagen.PERFIL))
                    .thenReturn(List.of(img("https://midominio/perfil.jpg")));

            // Imágenes portafolio
            when(imagenRepositorio.findByUsuarioIdUsuarioAndTipo(id, TipoImagen.PORTFOLIO))
                    .thenReturn(List.of(
                        img("https://midominio/p1.jpg"),
                        img("https://midominio/p2.jpg")
                    ));

            // Act
            UsuarioPerfilDTO dto = usuarioServicio.obtenerPerfilPorEmail("user@test.com");

            // Assert
            assertNotNull(dto);
            assertEquals(id, dto.getIdUsuario());
            assertEquals("user@test.com", dto.getEmail());
            assertEquals("Juan Pérez", dto.getNombreCompleto());
            assertEquals("juanp", dto.getNombreUsuario());
            assertEquals("Uruguay", dto.getPais());
            assertEquals("changuero", dto.getTipoCuenta());
            assertEquals(List.of("Plomería","Electricidad"), dto.getRubros());
            assertEquals("https://midominio/perfil.jpg", dto.getUrlImagenPerfil());
            assertEquals(List.of("https://midominio/p1.jpg","https://midominio/p2.jpg"), dto.getUrlsPortafolio());

            // Descripción se autogenera y se guarda
            assertNotNull(dto.getDescripcionPerfil());
            assertTrue(dto.getDescripcionPerfil().startsWith("Hola, soy Juan Pérez"));
            verify(usuarioRepositorio, times(1)).save(usuario);
        }

        @Test
        @DisplayName("Si no hay imagen de perfil, retorna placeholder por defecto")
        void perfil_placeholder_si_no_hay_imagen() {
            Long id = 2L;
            Usuario usuario = mockUsuario(
                id, "a@a.com", "Ana", "García", "anita",
                LocalDate.now().minusYears(20),
                "Bio", "CLIENTE", true, "UY", "$hash"
            );

            when(usuarioRepositorio.findByEmail("a@a.com"))
                    .thenReturn(Optional.of(usuario));

            when(imagenRepositorio.findByUsuarioIdUsuarioAndTipo(id, TipoImagen.PERFIL))
                    .thenReturn(List.of()); // vacío

            when(imagenRepositorio.findByUsuarioIdUsuarioAndTipo(id, TipoImagen.PORTFOLIO))
                    .thenReturn(List.of());

            UsuarioPerfilDTO dto = usuarioServicio.obtenerPerfilPorEmail("a@a.com");

            assertEquals(
                "https://cdn-icons-png.flaticon.com/512/149/149071.png",
                dto.getUrlImagenPerfil()
            );
            verify(usuarioRepositorio, never()).save(usuario); // no autocompletó descripción
        }

        @Test
        @DisplayName("Lanza excepción si el usuario no existe")
        void perfil_usuarioNoEncontrado() {
            when(usuarioRepositorio.findByEmail("x@x.com")).thenReturn(Optional.empty());
            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> usuarioServicio.obtenerPerfilPorEmail("x@x.com"));
            assertTrue(ex.getMessage().toLowerCase().contains("usuario no encontrado"));
        }
    }

    @Nested
    @DisplayName("obtenerTodos")
    class ObtenerTodosTests {
        @Test
        @DisplayName("Mapea usuarios a UsuarioListaDTO")
        void obtenerTodos_ok() {
            Usuario u1 = mockUsuario(1L, "u1@a.com", "Juan", "P", "juanp",
                    LocalDate.now().minusYears(30), "d1", "CLIENTE", true, "UY", "$h1");
            Usuario u2 = mockUsuario(2L, "u2@a.com", "Sofi", "Q", "sofiq",
                    LocalDate.now().minusYears(22), "d2", "CHANGUERO", false, "UY", "$h2");

            when(usuarioRepositorio.findAll()).thenReturn(List.of(u1, u2));

            List<UsuarioListaDTO> lista = usuarioServicio.obtenerTodos();

            assertEquals(2, lista.size());
            assertEquals(1L, lista.get(0).getIdUsuario());
            assertEquals("Juan P", lista.get(0).getNombreCompleto());
            assertEquals("juanp", lista.get(0).getNombreUsuario());
            assertEquals(2L, lista.get(1).getIdUsuario());
            assertEquals("Sofi Q", lista.get(1).getNombreCompleto());
            assertEquals("sofiq", lista.get(1).getNombreUsuario());
        }
    }

    @Nested
    @DisplayName("cambiarContrasena")
    class CambiarContrasenaTests {

        @Test
        @DisplayName("Éxito: actual coincide, nueva diferente, cumple política -> guarda hash nuevo")
        void cambiar_ok() {
            Usuario u = mockUsuario(7L, "mail@x.com", "Pepe", "L", "pepel",
                    LocalDate.now().minusYears(28), "desc", "CLIENTE", true, "UY",
                    "$2a$oldhash");

            when(usuarioRepositorio.findByEmail("mail@x.com"))
                    .thenReturn(Optional.of(u));

            when(passwordEncoder.matches("Actual123", "$2a$oldhash")).thenReturn(true);  // actual correcta
            when(passwordEncoder.matches("Nueva123", "$2a$oldhash")).thenReturn(false); // nueva distinta
            when(passwordEncoder.encode("Nueva123")).thenReturn("$2a$newhash");

            usuarioServicio.cambiarContrasena("mail@x.com", "Actual123", "Nueva123");

            verify(passwordEncoder).encode("Nueva123");
            verify(usuarioRepositorio).save(u);
            assertEquals("$2a$newhash", u.getContrasena());
        }

        @Test
        @DisplayName("Falla: contraseña actual incorrecta")
        void cambiar_falla_actualIncorrecta() {
            Usuario u = mockUsuario(3L, "a@b.com", "A", "B", "ab",
                    LocalDate.now().minusYears(18), "d", "CLIENTE", true, "UY",
                    "$2a$old");

            when(usuarioRepositorio.findByEmail("a@b.com"))
                    .thenReturn(Optional.of(u));

            when(passwordEncoder.matches("mal", "$2a$old")).thenReturn(false);

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> usuarioServicio.cambiarContrasena("a@b.com", "mal", "Nueva123"));
            assertTrue(ex.getMessage().toLowerCase().contains("actual no es correcta"));

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepositorio, never()).save(any());
        }

        @Test
        @DisplayName("Falla: nueva contraseña igual a la anterior")
        void cambiar_falla_nuevaIgual() {
            Usuario u = mockUsuario(4L, "c@d.com", "C", "D", "cd",
                    LocalDate.now().minusYears(19), "d", "CLIENTE", true, "UY",
                    "$2a$old");

            when(usuarioRepositorio.findByEmail("c@d.com"))
                    .thenReturn(Optional.of(u));

            when(passwordEncoder.matches("Actual123", "$2a$old")).thenReturn(true); // actual correcta
            when(passwordEncoder.matches("Actual123", "$2a$old")).thenReturn(true); // nueva igual a anterior

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> usuarioServicio.cambiarContrasena("c@d.com", "Actual123", "Actual123"));
            assertTrue(ex.getMessage().toLowerCase().contains("no puede ser igual"));

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepositorio, never()).save(any());
        }

        @Test
        @DisplayName("Falla: política mínima (menos de 8 caracteres / sin clases de caracteres)")
        void cambiar_falla_politica() {
            Usuario u = mockUsuario(5L, "p@p.com", "P", "Q", "pq",
                    LocalDate.now().minusYears(33), "d", "CLIENTE", true, "UY",
                    "$2a$old");

            when(usuarioRepositorio.findByEmail("p@p.com"))
                    .thenReturn(Optional.of(u));

            // Actual correcta, nueva distinta, pero política inválida
            when(passwordEncoder.matches("Actual123", "$2a$old")).thenReturn(true);
            when(passwordEncoder.matches("abc", "$2a$old")).thenReturn(false); // distinta, pero muy corta

            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> usuarioServicio.cambiarContrasena("p@p.com", "Actual123", "abc")); // < 8 chars
            // El método puede lanzar por longitud o por clases de caracteres
            assertTrue(
                ex.getMessage().contains("al menos 8")
                || ex.getMessage().contains("mayúscula")
                || ex.getMessage().contains("minúscula")
                || ex.getMessage().contains("número")
            );

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepositorio, never()).save(any());
        }

        @Test
        @DisplayName("Falla: usuario no encontrado")
        void cambiar_falla_usuarioNoEncontrado() {
            when(usuarioRepositorio.findByEmail("none@none.com")).thenReturn(Optional.empty());
            RuntimeException ex = assertThrows(RuntimeException.class,
                    () -> usuarioServicio.cambiarContrasena("none@none.com", "X", "Nueva123"));
            assertTrue(ex.getMessage().toLowerCase().contains("usuario no encontrado"));

            verify(passwordEncoder, never()).encode(anyString());
            verify(usuarioRepositorio, never()).save(any());
        }
    }
}

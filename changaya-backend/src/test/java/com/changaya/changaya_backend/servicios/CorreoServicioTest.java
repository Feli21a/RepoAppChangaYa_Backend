package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.test.util.ReflectionTestUtils;

import com.changaya.changaya_backend.modelos.TokenVerificacion;
import com.changaya.changaya_backend.modelos.Usuario;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
@DisplayName("CorreoServicio - Tests unitarios")
class CorreoServicioTest {

    @Mock
    private JavaMailSender mailSender;

    @InjectMocks
    private CorreoServicio correoServicio;

    private final String FROM = "noreply@changaya.com";
    private final String BASE_URL = "http://localhost:8080";

    @BeforeEach
    void setUp() {
        // Inyectamos los @Value privados del servicio
        ReflectionTestUtils.setField(correoServicio, "from", FROM);
        ReflectionTestUtils.setField(correoServicio, "backendBaseUrl", BASE_URL);
    }

    @Nested
    @DisplayName("enviarCorreo(...)")
    class EnviarCorreoTests {

        @Test
        @DisplayName("Envía el correo con from, to, subject y body correctos")
        void enviarCorreo_ok() {
            String to = "destinatario@test.com";
            String subject = "Asunto de prueba";
            String body = "Cuerpo del mensaje";

            correoServicio.enviarCorreo(to, subject, body);

            ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mailSender).send(captor.capture());
            SimpleMailMessage sent = captor.getValue();

            assertEquals(FROM, sent.getFrom());
            assertEquals(1, sent.getTo().length);
            assertEquals(to, sent.getTo()[0]);
            assertEquals(subject, sent.getSubject());
            assertEquals(body, sent.getText());
        }
    }

    @Nested
    @DisplayName("enviarCorreoVerificacion(usuario, token)")
    class EnviarCorreoVerificacionTests {

        @Test
        @DisplayName("Construye link con token, personaliza saludo y usa el asunto esperado")
        void enviarCorreoVerificacion_ok_conNombre() {
            // Usuario real (evitamos mocks innecesarios)
            Usuario u = new Usuario();
            u.setNombre("Juan");
            u.setEmail("juan@test.com");

            TokenVerificacion token = org.mockito.Mockito.mock(TokenVerificacion.class);
            when(token.getToken()).thenReturn("abc123");

            correoServicio.enviarCorreoVerificacion(u, token);

            ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mailSender).send(captor.capture());
            SimpleMailMessage sent = captor.getValue();

            assertEquals(FROM, sent.getFrom());
            assertEquals("juan@test.com", sent.getTo()[0]);
            assertEquals("Verificá tu cuenta en ChangaYa", sent.getSubject());

            String text = sent.getText();
            assertTrue(text.contains("Hola Juan,"), "Debe personalizar el saludo con el nombre");
            assertTrue(
                text.contains(BASE_URL + "/api/verificar?token=abc123"),
                "Debe incluir el link de verificación con el token"
            );
            assertTrue(text.contains("expira en 24 hs"), "Debe mencionar la expiración");
        }

        @Test
        @DisplayName("Si el nombre es null, usa 'usuario' como saludo por defecto")
        void enviarCorreoVerificacion_ok_sinNombre() {
            Usuario u = new Usuario();
            u.setNombre(null);
            u.setEmail("x@test.com");

            TokenVerificacion token = org.mockito.Mockito.mock(TokenVerificacion.class);
            when(token.getToken()).thenReturn("xyz789");

            correoServicio.enviarCorreoVerificacion(u, token);

            ArgumentCaptor<SimpleMailMessage> captor = ArgumentCaptor.forClass(SimpleMailMessage.class);
            verify(mailSender).send(captor.capture());
            SimpleMailMessage sent = captor.getValue();

            assertEquals("x@test.com", sent.getTo()[0]);
            String text = sent.getText();
            assertTrue(text.contains("Hola usuario,"), "Debe usar 'usuario' cuando no hay nombre");
            assertTrue(
                text.contains(BASE_URL + "/api/verificar?token=xyz789"),
                "Debe incluir el token correcto en el link"
            );
        }
    }
}

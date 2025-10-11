package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import static org.mockito.ArgumentMatchers.anyString;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.mockito.junit.jupiter.MockitoExtension;

import com.changaya.changaya_backend.DTOs.IA.ErrorIA;
import com.changaya.changaya_backend.DTOs.IA.RespuestaIA;
import com.changaya.changaya_backend.apis.ChatGPTClient;

@org.junit.jupiter.api.extension.ExtendWith(MockitoExtension.class)
@DisplayName("ModeracionServicioIA - Tests unitarios")
class ModeracionServicioIATest {

    @Mock
    private ChatGPTClient chatGPTClient;

    @InjectMocks
    private ModeracionServicioIA moderacionServicioIA;

    @Nested
    @DisplayName("validarChanga(...)")
    class ValidarChangaTests {

        @Test
        @DisplayName("JSON válido → mapea correctamente a RespuestaIA (valido=true, sin errores)")
        void validar_ok_jsonValido_sinErrores() {
            String raw = """
                {
                  "valido": true,
                  "errores": []
                }
                """;
            when(chatGPTClient.enviarPrompt(anyString())).thenReturn(raw);

            RespuestaIA out = moderacionServicioIA.validarChanga(
                "Pintar dormitorio",
                "Necesito pintar una habitación de 3x3 con látex",
                "Pintor"
            );

            assertNotNull(out);
            assertTrue(out.isValido());
            assertNotNull(out.getErrores());
            assertEquals(0, out.getErrores().size());

            // Se invoca el cliente una vez
            verify(chatGPTClient, times(1)).enviarPrompt(anyString());
        }

        @Test
        @DisplayName("JSON válido con errores → mapea correctamente campos/códigos/mensajes")
        void validar_ok_jsonValido_conErrores() {
            String raw = """
                {
                  "valido": false,
                  "errores": [
                    { "campo": "titulo", "codigo": "INVALIDO_CORTO", "mensaje": "El título debe tener al menos 5 caracteres" },
                    { "campo": "rubro", "codigo": "RUBRO_INCORRECTO", "mensaje": "El rubro no coincide con la necesidad" }
                  ]
                }
                """;
            when(chatGPTClient.enviarPrompt(anyString())).thenReturn(raw);

            RespuestaIA out = moderacionServicioIA.validarChanga(
                "Pint",
                "Pintar cuarto",
                "Electricista"
            );

            assertNotNull(out);
            assertFalse(out.isValido());
            assertNotNull(out.getErrores());
            assertEquals(2, out.getErrores().size());

            ErrorIA e0 = out.getErrores().get(0);
            assertEquals("titulo", e0.getCampo());
            assertEquals("INVALIDO_CORTO", e0.getCodigo());
            assertTrue(e0.getMensaje().toLowerCase().contains("al menos 5"));

            ErrorIA e1 = out.getErrores().get(1);
            assertEquals("rubro", e1.getCampo());
            assertEquals("RUBRO_INCORRECTO", e1.getCodigo());
            assertTrue(e1.getMensaje().toLowerCase().contains("no coincide"));
        }

        @Test
        @DisplayName("JSON inválido → activa fallback (valido=false, IA_PARSE_ERROR en errores)")
        void validar_jsonInvalido_fallbackIAParseError() {
            // La IA devolvió algo que no es JSON
            when(chatGPTClient.enviarPrompt(anyString())).thenReturn(">>> NOT_JSON <<<");

            RespuestaIA out = moderacionServicioIA.validarChanga(
                "Necesito plomero",
                "Se rompió un caño del baño",
                "Plomero"
            );

            assertNotNull(out);
            assertFalse(out.isValido());
            assertNotNull(out.getErrores());
            assertEquals(1, out.getErrores().size());

            ErrorIA err = out.getErrores().get(0);
            assertEquals("general", err.getCampo());
            assertEquals("IA_PARSE_ERROR", err.getCodigo());
            assertTrue(err.getMensaje().toLowerCase().contains("error procesando"));
        }

        @Test
        @DisplayName("El prompt enviado contiene título, descripción y rubro + reglas esperadas")
        void validar_promptContenido_correcto() {
            when(chatGPTClient.enviarPrompt(anyString())).thenReturn("""
                {"valido": true, "errores": []}
                """);

            String titulo = "Instalar ventilador de techo";
            String descripcion = "Comprar e instalar ventilador en dormitorio, trae toma y llave.";
            String rubro = "Electricista";

            moderacionServicioIA.validarChanga(titulo, descripcion, rubro);

            ArgumentCaptor<String> promptCap = ArgumentCaptor.forClass(String.class);
            verify(chatGPTClient).enviarPrompt(promptCap.capture());

            String prompt = promptCap.getValue();
            assertNotNull(prompt);

            // Contiene los datos inyectados
            assertTrue(prompt.contains("Título: " + titulo));
            assertTrue(prompt.contains("Descripción: " + descripcion));
            assertTrue(prompt.contains("Rubro: " + rubro));

            // Contiene fragmentos clave de las reglas y formato (para evitar regressions)
            assertTrue(prompt.contains("Rubros válidos:"));
            assertTrue(prompt.contains("\"valido\": true|false"));
            assertTrue(prompt.contains("\"errores\": ["));
            assertTrue(prompt.contains("\"campo\": \"titulo|descripcion|rubro|general\""));
            assertTrue(prompt.contains("FUERA_DE_DOMINIO"));
        }
    }
}

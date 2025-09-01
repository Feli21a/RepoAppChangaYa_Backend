package com.changaya.changaya_backend.servicios;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ErrorIA;
import com.changaya.changaya_backend.DTOs.RespuestaIA;
import com.changaya.changaya_backend.apis.ChatGPTClient;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ModeracionServicioIA {

    private final ChatGPTClient chatGPTClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public ModeracionServicioIA(ChatGPTClient chatGPTClient) {
        this.chatGPTClient = chatGPTClient;
    }

    public RespuestaIA validarChanga(String titulo, String descripcion, String rubro) {
        String prompt = """
            Actúa como moderador de contenido para una aplicación de changas (trabajos domésticos y servicios).

            ### Reglas de validación:
            1. El título y la descripción deben ser coherentes, respetuosos y representar una necesidad real (ej: cortar pasto, arreglar una canilla).
            2. No se permiten títulos o descripciones demasiado cortos o sin sentido (ej: "asd", "hola", "xxx", "111").
               - Un título válido debe tener al menos 5 caracteres con sentido.
               - Una descripción válida debe dar suficiente contexto sobre la necesidad.
            3. El rubro seleccionado debe corresponder a la necesidad descrita 
               (ej: si el usuario pide cortar pasto, el rubro debe ser "Jardinero").
            4. No se permiten insultos, contenido irrelevante ni estilo de redes sociales.

            ### Formato de respuesta:
            Responde SIEMPRE en JSON con la siguiente estructura:

            {
              "valido": true|false,
              "errores": [
                {
                  "campo": "titulo|descripcion|rubro",
                  "mensaje": "Explicación clara del error"
                }
              ]
            }

            ### Ejemplos:
            - Título: "asd" → {"valido": false, "errores": [{"campo": "titulo", "mensaje": "El título no tiene sentido"}]}
            - Descripción: "quiero likes en Instagram" → {"valido": false, "errores": [{"campo": "descripcion", "mensaje": "El contenido es irrelevante"}]}
            - Rubro: "Plomero" cuando la necesidad es "cortar pasto" → {"valido": false, "errores": [{"campo": "rubro", "mensaje": "El rubro no coincide con la solicitud"}]}
            - Título: "Necesito cortar el pasto", Descripción: "El jardín está muy crecido", Rubro: "Jardinero" → {"valido": true, "errores": []}

            ### Datos a validar:
            - Título: %s
            - Descripción: %s
            - Rubro: %s
            """.formatted(titulo, descripcion, rubro);

        String rawResponse = chatGPTClient.enviarPrompt(prompt);

        try {
            return mapper.readValue(rawResponse, RespuestaIA.class);
        } catch (Exception e) {
            // Si la IA no devuelve JSON válido, devolvemos error controlado
            RespuestaIA fallback = new RespuestaIA();
            fallback.setValido(false);
            fallback.setErrores(java.util.List.of(
                    new ErrorIA() {
                {
                    setCampo("general");
                    setCodigo("IA_PARSE_ERROR");
                    setMensaje("Error procesando la respuesta de la IA");
                }
            }
            ));
            return fallback;
        }

    }
}

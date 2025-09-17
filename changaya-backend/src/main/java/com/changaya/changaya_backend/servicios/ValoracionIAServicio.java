package com.changaya.changaya_backend.servicios;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.IA.PreguntaIARespuestaDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIAResultadoDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIASolicitudDTO;
import com.changaya.changaya_backend.apis.ChatGPTClient;
import com.fasterxml.jackson.databind.ObjectMapper;

@Service
public class ValoracionIAServicio {

    private final ChatGPTClient chatGPTClient;
    private final ObjectMapper mapper = new ObjectMapper();

    public ValoracionIAServicio(ChatGPTClient chatGPTClient) {
        this.chatGPTClient = chatGPTClient;
    }

    /**
     * Genera preguntas extra SOLO si alguna de las dimensiones tuvo puntaje
     * bajo (<=2).
     */
    public PreguntaIARespuestaDTO generarPreguntasExtra(ValoracionIASolicitudDTO dto) {
        StringBuilder negativos = new StringBuilder();

        if (dto.getCalidadTrabajo() <= 2) {
            negativos.append("- calidad de trabajo\n");
        }
        if (dto.getProfesionalismo() <= 2) {
            negativos.append("- profesionalismo\n");
        }
        if (dto.getComunicacion() <= 2) {
            negativos.append("- comunicación\n");
        }

        if (negativos.isEmpty()) {
            PreguntaIARespuestaDTO vacio = new PreguntaIARespuestaDTO();
            vacio.setPreguntas(java.util.Collections.emptyList()); // ⚡ nunca null
            return vacio;
        }

        String prompt = """
    El usuario dio bajas puntuaciones en:
    %s

    Genera MÁXIMO TRES preguntas adicionales en formato JSON para profundizar en esos puntos negativos.

    ⚠️ IMPORTANTE:
    - Las preguntas deben indagar en aspectos específicos y accionables, NO deben ser binarias de "sí/no".
    - Cada set de opciones debe dar contexto claro (ejemplo: "Llegó tarde", "No respetó acuerdos", "Fue descortés", "Otro").
    - Si hay más de una dimensión negativa, puedes generar una pregunta para cada dimensión.
    - Las opciones deben ser entre 3 y 5, diferenciadas y relevantes.

    Formato de salida esperado (SOLO JSON):
    {
      "preguntas": [
        {"dimension":"profesionalismo","pregunta":"texto","opciones":["opción1","opción2","opción3","opción4"]},
        {"dimension":"calidadTrabajo","pregunta":"texto","opciones":["opción1","opción2","opción3"]}
      ]
    }
    """.formatted(negativos);

        try {
            String raw = chatGPTClient.enviarPrompt(prompt);
            return mapper.readValue(raw, PreguntaIARespuestaDTO.class);
        } catch (Exception e) {
            System.err.println("⚠️ Error procesando preguntas extra IA: " + e.getMessage());
            // 🔹 fallback seguro
            PreguntaIARespuestaDTO fallback = new PreguntaIARespuestaDTO();
            fallback.setPreguntas(java.util.Collections.emptyList());
            return fallback;
        }
    }

    /**
     * Genera un resumen final de la valoración con IA.
     */
    public ValoracionIAResultadoDTO generarValoracion(ValoracionIASolicitudDTO dto) {
        StringBuilder extras = new StringBuilder();
        if (dto.getRespuestasExtra() != null && !dto.getRespuestasExtra().isEmpty()) {
            dto.getRespuestasExtra().forEach((k, v) -> {
                extras.append("- ").append(k).append(": ")
                        .append(String.join(", ", v))
                        .append("\n");
            });
        }

        String prompt = """
  Actúa como evaluador de servicios.

  Comentario inicial:
  "%s"

  Respuestas del cliente:
  - Calidad de trabajo: %d
  - Profesionalismo: %d
  - Comunicación: %d
  - ¿Recomienda al usuario?: %s
  %s

  Devuelve SOLO en JSON:
  {
    "puntuacion": número del 1 al 5 (promedio general según lo anterior),
    "calidadTrabajo": 1-5,
    "profesionalismo": 1-5,
    "comunicacion": 1-5,
    "recomendado": true/false,
    "resumenIA": "Resumen breve y objetivo de la valoración"
  }
  """.formatted(
                dto.getComentario() == null ? "" : dto.getComentario(),
                dto.getCalidadTrabajo(),
                dto.getProfesionalismo(),
                dto.getComunicacion(),
                dto.isRecomendado() ? "Sí" : "No",
                extras.toString()
        );

        try {
            String raw = chatGPTClient.enviarPrompt(prompt);
            return mapper.readValue(raw, ValoracionIAResultadoDTO.class);
        } catch (Exception e) {
            throw new RuntimeException("Error procesando resumen de IA: " + e.getMessage(), e);
        }
    }
}

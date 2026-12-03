package com.changaya.changaya_backend.servicios;

import org.springframework.beans.factory.annotation.Value;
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

    /** Interruptor general de OpenAI (ver application.properties). */
    @Value("${ia.habilitada:false}")
    private boolean iaHabilitada;

    public ValoracionIAServicio(ChatGPTClient chatGPTClient) {
        this.chatGPTClient = chatGPTClient;
    }

    /**
     * Genera preguntas extra SOLO si alguna de las dimensiones tuvo puntaje
     * bajo (<=2). Con la IA apagada no hay preguntas.
     */
    public PreguntaIARespuestaDTO generarPreguntasExtra(ValoracionIASolicitudDTO dto) {
        if (!iaHabilitada) {
            PreguntaIARespuestaDTO vacio = new PreguntaIARespuestaDTO();
            vacio.setPreguntas(java.util.Collections.emptyList());
            return vacio;
        }

        StringBuilder negativos = new StringBuilder();

        // 1. Detectar dimensiones débiles (menor a 3)
        if (dto.getCalidadTrabajo() < 3) {
            negativos.append("- calidad de trabajo\n");
        }
        if (dto.getProfesionalismo() < 3) {
            negativos.append("- profesionalismo\n");
        }
        if (dto.getComunicacion() < 3) {
            negativos.append("- comunicación\n");
        }

        // 2. Detectar comentarios poco informativos (cortos o genéricos)
        String comentario = dto.getComentario() == null ? "" : dto.getComentario().trim().toLowerCase();
        boolean comentarioPobre = comentario.isEmpty()
                || comentario.length() < 10
                || comentario.matches("(?i)^(ok|bien|normal|malo|bueno|regular|todo bien|todo ok|okey|más o menos)$");

        if (comentarioPobre && negativos.isEmpty()) {
            negativos.append("- falta de detalle en el comentario\n");
        }

        // Si no hay razones para preguntar, devolver vacío
        if (negativos.isEmpty()) {
            PreguntaIARespuestaDTO vacio = new PreguntaIARespuestaDTO();
            vacio.setPreguntas(java.util.Collections.emptyList());
            return vacio;
        }

        // Prompt mejorado
        String prompt = """
    El usuario dio bajas puntuaciones o brindó un comentario poco informativo:
    %s

    Genera MÁXIMO TRES preguntas adicionales en formato JSON para profundizar en los puntos débiles.

    IMPORTANTE:
    - Si el comentario es muy corto o no describe bien la experiencia, genera preguntas generales para comprender mejor su percepción.
    - Si hay dimensiones específicas con bajo puntaje (menor a 3), enfoca las preguntas en esas dimensiones.
    - Las preguntas deben ser claras, accionables y no binarias ("sí/no").
    - Cada pregunta debe tener entre 3 y 5 opciones, concisas y diferenciadas.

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
            PreguntaIARespuestaDTO fallback = new PreguntaIARespuestaDTO();
            fallback.setPreguntas(java.util.Collections.emptyList());
            return fallback;
        }
    }

    
    /**
     * Genera los puntajes finales y un resumen de la valoración con IA. Con la
     * IA apagada, o si OpenAI falla, se usan los puntajes que puso la persona
     * (así la valoración se guarda igual, sin resumen).
     */
    public ValoracionIAResultadoDTO generarValoracion(ValoracionIASolicitudDTO dto) {
        if (!iaHabilitada) {
            return resultadoSinIA(dto);
        }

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
            System.err.println("⚠️ Error procesando resumen de IA, se guarda sin IA: " + e.getMessage());
            return resultadoSinIA(dto);
        }
    }

    /** Resultado con los puntajes tal cual los puso la persona y sin resumen. */
    private ValoracionIAResultadoDTO resultadoSinIA(ValoracionIASolicitudDTO dto) {
        ValoracionIAResultadoDTO resultado = new ValoracionIAResultadoDTO();
        resultado.setCalidadTrabajo(dto.getCalidadTrabajo());
        resultado.setProfesionalismo(dto.getProfesionalismo());
        resultado.setComunicacion(dto.getComunicacion());
        resultado.setPuntuacion((int) Math.round(
                (dto.getCalidadTrabajo() + dto.getProfesionalismo() + dto.getComunicacion()) / 3.0));
        resultado.setRecomendado(dto.isRecomendado());
        resultado.setResumenIA(null);
        return resultado;
    }
}

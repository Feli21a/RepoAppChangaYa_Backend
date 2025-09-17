package com.changaya.changaya_backend.DTOs.IA;

import java.util.List;

public class PreguntaIARespuestaDTO {

    private List<PreguntaDTO> preguntas;

    public List<PreguntaDTO> getPreguntas() {
        return preguntas;
    }

    public void setPreguntas(List<PreguntaDTO> preguntas) {
        this.preguntas = preguntas;
    }

    public static class PreguntaDTO {

        private String dimension; // calidadTrabajo, profesionalismo, comunicacion, extra (opcional)
        private String pregunta;
        private List<String> opciones;

        public String getDimension() {
            return dimension;
        }

        public void setDimension(String dimension) {
            this.dimension = dimension;
        }

        public String getPregunta() {
            return pregunta;
        }

        public void setPregunta(String pregunta) {
            this.pregunta = pregunta;
        }

        public List<String> getOpciones() {
            return opciones;
        }

        public void setOpciones(List<String> opciones) {
            this.opciones = opciones;
        }
    }
}

package com.changaya.changaya_backend.DTOs.IA;

import java.util.List;
import java.util.Map;

public class ValoracionIASolicitudDTO {

    private Long idChanga; // 👈 NUEVO
    private String comentario; // opcional (libre)

    // 🔹 Preguntas base fijas (siempre en formulario)
    private int calidadTrabajo;
    private int profesionalismo;
    private int comunicacion;
    private boolean recomendado;

    // 🔹 Respuestas adicionales (solo si IA hizo preguntas extra)
    private Map<String, List<String>> respuestasExtra;

    // Getters y Setters
    public Long getIdChanga() {
        return idChanga;
    }

    public void setIdChanga(Long idChanga) {
        this.idChanga = idChanga;
    }

    public String getComentario() {
        return comentario;
    }

    public void setComentario(String comentario) {
        this.comentario = comentario;
    }

    public int getCalidadTrabajo() {
        return calidadTrabajo;
    }

    public void setCalidadTrabajo(int calidadTrabajo) {
        this.calidadTrabajo = calidadTrabajo;
    }

    public int getProfesionalismo() {
        return profesionalismo;
    }

    public void setProfesionalismo(int profesionalismo) {
        this.profesionalismo = profesionalismo;
    }

    public int getComunicacion() {
        return comunicacion;
    }

    public void setComunicacion(int comunicacion) {
        this.comunicacion = comunicacion;
    }

    public boolean isRecomendado() {
        return recomendado;
    }

    public void setRecomendado(boolean recomendado) {
        this.recomendado = recomendado;
    }

    public Map<String, List<String>> getRespuestasExtra() {
        return respuestasExtra;
    }

    public void setRespuestasExtra(Map<String, List<String>> respuestasExtra) {
        this.respuestasExtra = respuestasExtra;
    }
}

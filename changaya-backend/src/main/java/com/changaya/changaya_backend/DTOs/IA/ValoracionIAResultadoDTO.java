package com.changaya.changaya_backend.DTOs.IA;

public class ValoracionIAResultadoDTO {

    private int puntuacion;        // Promedio global
    private int calidadTrabajo;
    private int profesionalismo;
    private int comunicacion;

    private boolean recomendado;   // Nueva pregunta general
    private String resumenIA;   // Resumen generado por IA

    // Getters y Setters
    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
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

    public String getResumenIA() {
        return resumenIA;
    }

    public void setResumenIA(String resumenIA) {
        this.resumenIA = resumenIA;
    }
}

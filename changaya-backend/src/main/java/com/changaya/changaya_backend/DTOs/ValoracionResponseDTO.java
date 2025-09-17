package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

public class ValoracionResponseDTO {

    private Long idValoracion;
    private int puntuacion;
    private String comentario;
    private int calidadTrabajo;
    private int profesionalismo;
    private int comunicacion;
    private LocalDateTime fechaValoracion;
    private boolean recomendado;
    private String resumenIA;

    // Datos del emisor
    private Long idEmisor;
    private String nombreUsuarioEmisor;
    private String urlImagenEmisor;

    // Datos del receptor
    private Long idReceptor;
    private String nombreUsuarioReceptor;

    // === Getters y Setters ===
    public Long getIdValoracion() {
        return idValoracion;
    }

    public void setIdValoracion(Long idValoracion) {
        this.idValoracion = idValoracion;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void setPuntuacion(int puntuacion) {
        this.puntuacion = puntuacion;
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

    public LocalDateTime getFechaValoracion() {
        return fechaValoracion;
    }

    public void setFechaValoracion(LocalDateTime fechaValoracion) {
        this.fechaValoracion = fechaValoracion;
    }

    public Long getIdEmisor() {
        return idEmisor;
    }

    public void setIdEmisor(Long idEmisor) {
        this.idEmisor = idEmisor;
    }

    public String getNombreUsuarioEmisor() {
        return nombreUsuarioEmisor;
    }

    public void setNombreUsuarioEmisor(String nombreUsuarioEmisor) {
        this.nombreUsuarioEmisor = nombreUsuarioEmisor;
    }

    public String getUrlImagenEmisor() {
        return urlImagenEmisor;
    }

    public void setUrlImagenEmisor(String urlImagenEmisor) {
        this.urlImagenEmisor = urlImagenEmisor;
    }

    public Long getIdReceptor() {
        return idReceptor;
    }

    public void setIdReceptor(Long idReceptor) {
        this.idReceptor = idReceptor;
    }

    public String getNombreUsuarioReceptor() {
        return nombreUsuarioReceptor;
    }

    public void setNombreUsuarioReceptor(String nombreUsuarioReceptor) {
        this.nombreUsuarioReceptor = nombreUsuarioReceptor;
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

package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "valoracion")
public class Valoracion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_valoracion")
    private Long idValoracion;

    @ManyToOne
    @JoinColumn(name = "id_changa", nullable = true)
    private Changa changa;

    @ManyToOne
    @JoinColumn(name = "id_emisor", nullable = false)
    private Usuario emisor;

    @ManyToOne
    @JoinColumn(name = "id_receptor", nullable = false)
    private Usuario receptor;

    @Column(name = "puntuacion", nullable = false)
    private int puntuacion;

    @Column(name = "comentario")
    private String comentario;

    @Column(name = "calidad_trabajo", nullable = false)
    private int calidadTrabajo;

    @Column(name = "profesionalismo", nullable = false)
    private int profesionalismo;

    @Column(name = "comunicacion", nullable = false)
    private int comunicacion;

    @Column(name = "fecha_valoracion")
    private LocalDateTime fechaValoracion;

    @Column(name = "recomendado", nullable = false)
    private boolean recomendado;

    @Column(name = "resumen_ia")
    private String resumenIA;

    // === Constructores ===
    public Valoracion() {
    }

    public Valoracion(Changa changa, Usuario emisor, Usuario receptor, int puntuacion, String comentario,
            int calidadTrabajo, int profesionalismo, int comunicacion,
            LocalDateTime fechaValoracion, boolean recomendado, String resumenIA) {
        this.changa = changa;
        this.emisor = emisor;
        this.receptor = receptor;
        this.puntuacion = puntuacion;
        this.comentario = comentario;
        this.calidadTrabajo = calidadTrabajo;
        this.profesionalismo = profesionalismo;
        this.comunicacion = comunicacion;
        this.fechaValoracion = fechaValoracion;
        this.recomendado = recomendado;
        this.resumenIA = resumenIA;
    }

    // === Getters y Setters ===
    public Long getIdValoracion() {
        return idValoracion;
    }

    public void setIdValoracion(Long idValoracion) {
        this.idValoracion = idValoracion;
    }

    public Changa getChanga() {
        return changa;
    }

    public void setChanga(Changa changa) {
        this.changa = changa;
    }

    public Usuario getEmisor() {
        return emisor;
    }

    public void setEmisor(Usuario emisor) {
        this.emisor = emisor;
    }

    public Usuario getReceptor() {
        return receptor;
    }

    public void setReceptor(Usuario receptor) {
        this.receptor = receptor;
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

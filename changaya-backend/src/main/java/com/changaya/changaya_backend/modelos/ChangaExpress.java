package com.changaya.changaya_backend.modelos;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "changa_express")
public class ChangaExpress {

    @Id
    private Integer idChangaExpress;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_changa")
    private Changa changa;

    @Column(name = "fecha_realizacion", nullable = false)
    private LocalDateTime fechaRealizacion;

    @Column(name = "duracion_horas")
    private BigDecimal duracionHoras;

    // Constructor vacío
    public ChangaExpress() {
    }

    // Constructor con campos
    public ChangaExpress(Changa changa, LocalDateTime fechaRealizacion, BigDecimal duracionHoras) {
        this.changa = changa;
        this.fechaRealizacion = fechaRealizacion;
        this.duracionHoras = duracionHoras;
    }

    // Getters y setters
    public Integer getIdChangaExpress() {
        return idChangaExpress;
    }

    public void setIdChangaExpress(Integer idChanga) {
        this.idChangaExpress = idChanga;
    }

    public Changa getChanga() {
        return changa;
    }

    public void setChanga(Changa changa) {
        this.changa = changa;
    }

    public LocalDateTime getFechaRealizacion() {
        return fechaRealizacion;
    }

    public void setFechaRealizacion(LocalDateTime fechaRealizacion) {
        this.fechaRealizacion = fechaRealizacion;
    }

    public BigDecimal getDuracionHoras() {
        return duracionHoras;
    }

    public void setDuracionHoras(BigDecimal duracionHoras) {
        this.duracionHoras = duracionHoras;
    }
}

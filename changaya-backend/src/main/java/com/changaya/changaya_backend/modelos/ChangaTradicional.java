package com.changaya.changaya_backend.modelos;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "changa_tradicional")
public class ChangaTradicional {

    @Id
    @Column(name = "id_changa")
    private Long idChangaTradicional;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_changa")
    private Changa changa;

    @Column(name = "fecha_inicio_estimada")
    private LocalDate fechaInicioEstimada;

    @Column(name = "duracion_estimada")
    private Integer duracionEstimada;

    public ChangaTradicional() {
    }

    public ChangaTradicional(Changa changa, LocalDate fechaInicioEstimada, Integer duracionEstimada) {
        this.changa = changa;
        this.fechaInicioEstimada = fechaInicioEstimada;
        this.duracionEstimada = duracionEstimada;
    }

    public Long getIdChangaTradicional() {
        return idChangaTradicional;
    }

    public void setIdChangaTradicional(Long idChanga) {
        this.idChangaTradicional = idChanga;
    }

    public Changa getChanga() {
        return changa;
    }

    public void setChanga(Changa changa) {
        this.changa = changa;
    }

    public LocalDate getFechaInicioEstimada() {
        return fechaInicioEstimada;
    }

    public void setFechaInicioEstimada(LocalDate fechaInicioEstimada) {
        this.fechaInicioEstimada = fechaInicioEstimada;
    }

    public Integer getDuracionEstimada() {
        return duracionEstimada;
    }

    public void setDuracionEstimada(Integer duracionEstimada) {
        this.duracionEstimada = duracionEstimada;
    }
}

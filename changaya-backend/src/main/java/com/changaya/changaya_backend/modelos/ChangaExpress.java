package com.changaya.changaya_backend.modelos;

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
    private Long idChangaExpress;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_changa")
    private Changa changa;

    @Column(name = "fecha_realizacion", nullable = false)
    private LocalDateTime fechaRealizacion;

    // Constructor vacío
    public ChangaExpress() {
    }

    // Constructor con campos
    public ChangaExpress(Changa changa, LocalDateTime fechaRealizacion) {
        this.changa = changa;
        this.fechaRealizacion = fechaRealizacion;
    }

    // Getters y setters
    public Long getIdChangaExpress() {
        return idChangaExpress;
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
}

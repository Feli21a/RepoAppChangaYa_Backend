package com.changaya.changaya_backend.modelos;

import java.time.LocalDate;
import java.util.List;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToMany;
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

    @OneToMany(mappedBy = "changaTradicional", cascade = CascadeType.ALL, orphanRemoval = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private List<Postulacion> postulaciones;

    // === Constructores ===
    public ChangaTradicional() {
    }

    public ChangaTradicional(Changa changa, LocalDate fechaInicioEstimada) {
        this.changa = changa;
        this.fechaInicioEstimada = fechaInicioEstimada;
    }

    // === Getters y Setters ===
    public Long getIdChangaTradicional() {
        return idChangaTradicional;
    }

    public void setIdChangaTradicional(Long idChangaTradicional) {
        this.idChangaTradicional = idChangaTradicional;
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

    public List<Postulacion> getPostulaciones() {
        return postulaciones;
    }

    public void setPostulaciones(List<Postulacion> postulaciones) {
        this.postulaciones = postulaciones;
    }
}

package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.MotivoCancelacion;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

/**
 * RF13: historial de cancelaciones de changueros. Queda guardado aunque la
 * changa se reabra, para no dejar que el mismo changuero la vuelva a tomar
 * y para que más adelante cuente en su reputación.
 */
@Entity
@Table(name = "cancelacion_changa")
public class CancelacionChanga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cancelacion")
    private Long idCancelacion;

    @ManyToOne
    @JoinColumn(name = "id_changa", nullable = false)
    private Changa changa;

    @ManyToOne
    @JoinColumn(name = "id_changuero", nullable = false)
    private Usuario changuero;

    @Enumerated(EnumType.STRING)
    @Column(name = "motivo", nullable = false, length = 40)
    private MotivoCancelacion motivo;

    @Column(name = "detalle", columnDefinition = "TEXT")
    private String detalle;

    // En qué estado estaba la changa al cancelar (PENDIENTE o EN CURSO).
    @Column(name = "estado_anterior")
    private EstadoChanga estadoAnterior;

    @Column(name = "fecha", nullable = false)
    private LocalDateTime fecha;

    public CancelacionChanga() {
    }

    public CancelacionChanga(Changa changa, Usuario changuero, MotivoCancelacion motivo, String detalle,
            EstadoChanga estadoAnterior, LocalDateTime fecha) {
        this.changa = changa;
        this.changuero = changuero;
        this.motivo = motivo;
        this.detalle = detalle;
        this.estadoAnterior = estadoAnterior;
        this.fecha = fecha;
    }

    public Long getIdCancelacion() {
        return idCancelacion;
    }

    public Changa getChanga() {
        return changa;
    }

    public Usuario getChanguero() {
        return changuero;
    }

    public MotivoCancelacion getMotivo() {
        return motivo;
    }

    public String getDetalle() {
        return detalle;
    }

    public EstadoChanga getEstadoAnterior() {
        return estadoAnterior;
    }

    public LocalDateTime getFecha() {
        return fecha;
    }
}

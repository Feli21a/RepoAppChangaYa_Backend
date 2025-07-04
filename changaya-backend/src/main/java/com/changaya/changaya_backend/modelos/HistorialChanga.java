package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "historial_changa")
public class HistorialChanga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial_changa")
    private Long idHistorialChanga;

    @OneToOne
    @JoinColumn(name = "id_changa", unique = true, nullable = false)
    private Changa changa;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_valoracion")
    private Valoracion valoracion;

    @Column(name = "fecha_inicio")
    private LocalDateTime fechaInicio;

    @Column(name = "fecha_fin")
    private LocalDateTime fechaFin;

    @Column(name = "estado")
    private String estado;

    // === Constructores ===
    public HistorialChanga() {}

    public HistorialChanga(Changa changa, Usuario usuario, Valoracion valoracion,
                           LocalDateTime fechaInicio, LocalDateTime fechaFin, String estado) {
        this.changa = changa;
        this.usuario = usuario;
        this.valoracion = valoracion;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.estado = estado;
    }

    // === Getters y Setters ===
    public Long getIdHistorialChanga() { return idHistorialChanga; }
    public void setIdHistorialChanga(Long idHistorialChanga) { this.idHistorialChanga = idHistorialChanga; }

    public Changa getChanga() { return changa; }
    public void setChanga(Changa changa) { this.changa = changa; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Valoracion getValoracion() { return valoracion; }
    public void setValoracion(Valoracion valoracion) { this.valoracion = valoracion; }

    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public void setFechaInicio(LocalDateTime fechaInicio) { this.fechaInicio = fechaInicio; }

    public LocalDateTime getFechaFin() { return fechaFin; }
    public void setFechaFin(LocalDateTime fechaFin) { this.fechaFin = fechaFin; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}

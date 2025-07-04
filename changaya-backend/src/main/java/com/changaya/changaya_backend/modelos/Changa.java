package com.changaya.changaya_backend.modelos;

import java.math.BigDecimal;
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
@Table(name = "changa")
public class Changa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_changa")
    private Long idChanga;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @ManyToOne
    @JoinColumn(name = "id_rubro", nullable = false)
    private Rubro rubro;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;

    @Column(name = "fecha_limite")
    private LocalDateTime fechaLimite;

    private BigDecimal presupuesto;

    @Column(nullable = false)
    private String estado;

    @Column(name = "tipo_changa", nullable = false)
    private String tipoChanga;

    // === Constructor vacío ===
    public Changa() {}

    // === Constructor completo ===
    public Changa(Long id, Usuario usuario, Rubro rubro, LocalDateTime fechaCreacion,
                  LocalDateTime fechaLimite, BigDecimal presupuesto,
                  String estado, String tipoChanga) {
        this.idChanga = id;
        this.usuario = usuario;
        this.rubro = rubro;
        this.fechaCreacion = fechaCreacion;
        this.fechaLimite = fechaLimite;
        this.presupuesto = presupuesto;
        this.estado = estado;
        this.tipoChanga = tipoChanga;
    }

    // === Getters y Setters ===
    public Long getIdChanga() { return idChanga; }
    public void setId(Long id) { this.idChanga = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Rubro getRubro() { return rubro; }
    public void setRubro(Rubro rubro) { this.rubro = rubro; }

    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public void setFechaCreacion(LocalDateTime fechaCreacion) { this.fechaCreacion = fechaCreacion; }

    public LocalDateTime getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDateTime fechaLimite) { this.fechaLimite = fechaLimite; }

    public BigDecimal getPresupuesto() { return presupuesto; }
    public void setPresupuesto(BigDecimal presupuesto) { this.presupuesto = presupuesto; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public String getTipoChanga() { return tipoChanga; }
    public void setTipoChanga(String tipoChanga) { this.tipoChanga = tipoChanga; }
}

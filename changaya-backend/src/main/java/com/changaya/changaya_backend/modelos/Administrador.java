package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "administrador")
public class Administrador {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_administrador")
    private Long idAdministrador;

    @OneToOne
    @JoinColumn(name = "id_usuario", unique = true, nullable = false)
    private Usuario usuario;

    private Boolean activo;

    @Column(name = "fecha_asignacion")
    private LocalDateTime fechaAsignacion;

    // === Constructor vacío ===
    public Administrador() {}

    // === Constructor completo ===
    public Administrador(Long id, Usuario usuario, Boolean activo, LocalDateTime fechaAsignacion) {
        this.idAdministrador = id;
        this.usuario = usuario;
        this.activo = activo;
        this.fechaAsignacion = fechaAsignacion;
    }

    // === Getters y Setters ===
    public Long getIdAdministrador() {
        return idAdministrador;
    }

    public void setId(Long id) {
        this.idAdministrador = id;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }

    public LocalDateTime getFechaAsignacion() {
        return fechaAsignacion;
    }

    public void setFechaAsignacion(LocalDateTime fechaAsignacion) {
        this.fechaAsignacion = fechaAsignacion;
    }
}

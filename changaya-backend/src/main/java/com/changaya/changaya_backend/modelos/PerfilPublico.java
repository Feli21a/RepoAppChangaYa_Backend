package com.changaya.changaya_backend.modelos;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "perfil_publico")
public class PerfilPublico {

    @Id
    @Column(name = "id_usuario")
    private Long idPerfilPublico;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "promedio_valoracion")
    private BigDecimal promedioValoracion;

    // === Constructor vacío ===
    public PerfilPublico() {
    }

    // === Constructor completo ===
    public PerfilPublico(Usuario usuario, String descripcion, BigDecimal promedioValoracion) {
        this.usuario = usuario;
        this.descripcion = descripcion;
        this.promedioValoracion = promedioValoracion;
    }

    // === Getters y Setters ===
    public Long getIdPerfilPublico() {
        return idPerfilPublico;
    }

    public void setIdPerfilPublico(Long idPerfilPublico) {
        this.idPerfilPublico = idPerfilPublico;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public BigDecimal getPromedioValoracion() {
        return promedioValoracion;
    }

    public void setPromedioValoracion(BigDecimal promedioValoracion) {
        this.promedioValoracion = promedioValoracion;
    }
}

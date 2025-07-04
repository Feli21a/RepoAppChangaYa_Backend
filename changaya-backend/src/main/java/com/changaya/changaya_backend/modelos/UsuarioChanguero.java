package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuariochanguero") // nombre exacto de la tabla en SQL
public class UsuarioChanguero {

    @Id
    @Column(name = "id_usuario")
    private Long idUsuarioChanguero;

    @OneToOne
    @MapsId
    @JoinColumn(name = "id_usuario")
    private PerfilPublico perfilPublico;

    // === Constructor vacío ===
    public UsuarioChanguero() {}

    // === Constructor completo ===
    public UsuarioChanguero(PerfilPublico perfilPublico) {
        this.perfilPublico = perfilPublico;
        this.idUsuarioChanguero = perfilPublico.getIdPerfilPublico();
    }

    // === Getters y Setters ===
    public Long getIdUsuarioChanguero() {
        return idUsuarioChanguero;
    }

    public void setIdUsuarioChanguero(Long idUsuarioChanguero) {
        this.idUsuarioChanguero = idUsuarioChanguero;
    }

    public PerfilPublico getPerfilPublico() {
        return perfilPublico;
    }

    public void setPerfilPublico(PerfilPublico perfilPublico) {
        this.perfilPublico = perfilPublico;
        this.idUsuarioChanguero = perfilPublico.getIdPerfilPublico();
    }
}

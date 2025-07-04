package com.changaya.changaya_backend.modelos;

import jakarta.persistence.*;

@Entity
@Table(name = "usuario_distintivo")
public class UsuarioDistintivo {

    @EmbeddedId
    private UsuarioDistintivoId id;

    @ManyToOne
    @MapsId("idUsuario")
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne
    @MapsId("idDistintivo")
    @JoinColumn(name = "id_distintivo")
    private Distintivo distintivo;

    // === Constructores ===
    public UsuarioDistintivo() {}

    public UsuarioDistintivo(Usuario usuario, Distintivo distintivo) {
        this.usuario = usuario;
        this.distintivo = distintivo;
        this.id = new UsuarioDistintivoId(usuario.getIdUsuario(), distintivo.getIdDistintivo());
    }

    // === Getters y Setters ===
    public UsuarioDistintivoId getId() { return id; }
    public void setId(UsuarioDistintivoId id) { this.id = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public Distintivo getDistintivo() { return distintivo; }
    public void setDistintivo(Distintivo distintivo) { this.distintivo = distintivo; }
}

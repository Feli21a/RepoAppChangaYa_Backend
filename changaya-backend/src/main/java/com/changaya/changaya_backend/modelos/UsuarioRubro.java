package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "usuario_rubro")
@IdClass(UsuarioRubroId.class)
public class UsuarioRubro {

    @Id
    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Id
    @ManyToOne
    @JoinColumn(name = "id_rubro", nullable = false)
    private Rubro rubro;

    // === Constructor vacío ===
    public UsuarioRubro() {}

    // === Constructor completo ===
    public UsuarioRubro(Usuario usuario, Rubro rubro) {
        this.usuario = usuario;
        this.rubro = rubro;
    }

    // === Getters y Setters ===
    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public Rubro getRubro() {
        return rubro;
    }

    public void setRubro(Rubro rubro) {
        this.rubro = rubro;
    }
}

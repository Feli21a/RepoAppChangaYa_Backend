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
    private Usuario idUsuario;

    @Id
    @ManyToOne
    @JoinColumn(name = "id_rubro", nullable = false)
    private Rubro idRubro;

    // === Constructor vacío ===
    public UsuarioRubro() {}

    // === Constructor completo ===
    public UsuarioRubro(Usuario usuario, Rubro rubro) {
        this.idUsuario = usuario;
        this.idRubro = rubro;
    }

    // === Getters y Setters ===
    public Usuario getUsuario() {
        return idUsuario;
    }

    public void setUsuario(Usuario usuario) {
        this.idUsuario = usuario;
    }

    public Rubro getRubro() {
        return idRubro;
    }

    public void setRubro(Rubro rubro) {
        this.idRubro = rubro;
    }
}

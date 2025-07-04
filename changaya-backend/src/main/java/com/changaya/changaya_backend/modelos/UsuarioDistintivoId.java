package com.changaya.changaya_backend.modelos;

import java.io.Serializable;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

@Embeddable
public class UsuarioDistintivoId implements Serializable {

    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(name = "id_distintivo")
    private Long idDistintivo;

    // === Constructores ===
    public UsuarioDistintivoId() {}

    public UsuarioDistintivoId(Long idUsuario, Long idDistintivo) {
        this.idUsuario = idUsuario;
        this.idDistintivo = idDistintivo;
    }

    // === Getters, Setters, equals y hashCode ===
    public Long getIdUsuario() { return idUsuario; }
    public void setIdUsuario(Long idUsuario) { this.idUsuario = idUsuario; }

    public Long getIdDistintivo() { return idDistintivo; }
    public void setIdDistintivo(Long idDistintivo) { this.idDistintivo = idDistintivo; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof UsuarioDistintivoId that)) return false;
        return Objects.equals(idUsuario, that.idUsuario) &&
               Objects.equals(idDistintivo, that.idDistintivo);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, idDistintivo);
    }
}

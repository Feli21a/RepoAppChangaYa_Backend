package com.changaya.changaya_backend.modelos;

import java.io.Serializable;
import java.util.Objects;

public class UsuarioRubroId implements Serializable {

    private Long idUsuario;
    private Long idRubro;

    public UsuarioRubroId() {
    }

    public UsuarioRubroId(Long idUsuario, Long idRubro) {
        this.idUsuario = idUsuario;
        this.idRubro = idRubro;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof UsuarioRubroId)) {
            return false;
        }
        UsuarioRubroId that = (UsuarioRubroId) o;
        return Objects.equals(idUsuario, that.idUsuario)
                && Objects.equals(idRubro, that.idRubro);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idUsuario, idRubro);
    }
}

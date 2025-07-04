package com.changaya.changaya_backend.modelos;
import java.io.Serializable;
import java.util.Objects;

public class SuscripcionVentajaId implements Serializable {

    private Long idSuscripcion;
    private Long idVentaja; // <-- minúscula la "i"

    public SuscripcionVentajaId() {}

    public SuscripcionVentajaId(Long idSuscripcion, Long idVentaja) {
        this.idSuscripcion = idSuscripcion;
        this.idVentaja = idVentaja;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SuscripcionVentajaId)) return false;
        SuscripcionVentajaId that = (SuscripcionVentajaId) o;
        return Objects.equals(idSuscripcion, that.idSuscripcion) &&
               Objects.equals(idVentaja, that.idVentaja);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idSuscripcion, idVentaja);
    }
}
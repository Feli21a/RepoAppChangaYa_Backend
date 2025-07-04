package com.changaya.changaya_backend.modelos;
import java.io.Serializable;
import java.util.Objects;

public class SuscripcionVentajaId implements Serializable {

    private Long suscripcion;
    private Long ventaja;

    public SuscripcionVentajaId() {}

    public SuscripcionVentajaId(Long suscripcion, Long ventaja) {
        this.suscripcion = suscripcion;
        this.ventaja = ventaja;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SuscripcionVentajaId)) return false;
        SuscripcionVentajaId that = (SuscripcionVentajaId) o;
        return Objects.equals(suscripcion, that.suscripcion) &&
               Objects.equals(ventaja, that.ventaja);
    }

    @Override
    public int hashCode() {
        return Objects.hash(suscripcion, ventaja);
    }
}

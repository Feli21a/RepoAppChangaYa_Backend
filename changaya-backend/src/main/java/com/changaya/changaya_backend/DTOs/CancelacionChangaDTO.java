package com.changaya.changaya_backend.DTOs;

/**
 * RF13: pedido del changuero para cancelar. {@code motivo} es el nombre de
 * MotivoCancelacion (por ejemplo "IMPREVISTO_PERSONAL"); {@code detalle} es
 * obligatorio si el motivo es OTRO.
 */
public class CancelacionChangaDTO {

    private String motivo;
    private String detalle;

    public String getMotivo() {
        return motivo;
    }

    public void setMotivo(String motivo) {
        this.motivo = motivo;
    }

    public String getDetalle() {
        return detalle;
    }

    public void setDetalle(String detalle) {
        this.detalle = detalle;
    }
}

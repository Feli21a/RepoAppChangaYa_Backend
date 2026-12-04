package com.changaya.changaya_backend.enums;

/**
 * Estados de una changa.
 *
 * Flujo: ACTIVA → PENDIENTE (hay changuero asignado) → EN_CURSO (los dos
 * confirmaron en el chat) → PENDIENTE_CONFIRMACION (el changuero la dio por
 * terminada con evidencia, RF35) → FINALIZADA (el cliente confirmó).
 * Desde ACTIVA puede pasar a EXPIRADA si nadie la toma a tiempo (RF54).
 *
 * En la base se guarda {@link #getValor()} (ver EstadoChangaConverter), que es
 * el mismo texto que se usaba antes del enum: así las filas viejas se leen sin
 * migración y la API sigue devolviendo los mismos strings al front
 * (por ejemplo "EN CURSO", con espacio).
 */
public enum EstadoChanga {
    ACTIVA("ACTIVA"),
    PENDIENTE("PENDIENTE"),
    EN_CURSO("EN CURSO"),
    PENDIENTE_CONFIRMACION("PENDIENTE_CONFIRMACION"),
    FINALIZADA("FINALIZADA"),
    // RF54: nadie la tomó a tiempo (Express 24 h, Tradicional 72 h). El dueño
    // la puede re-publicar y vuelve a ACTIVA.
    EXPIRADA("EXPIRADA");

    private final String valor;

    EstadoChanga(String valor) {
        this.valor = valor;
    }

    /** Texto que se guarda en la base y se manda al front. */
    public String getValor() {
        return valor;
    }

    /** Acepta el texto de la base ("EN CURSO") o el nombre del enum ("EN_CURSO"). */
    public static EstadoChanga desdeValor(String valor) {
        if (valor == null) {
            return null;
        }
        String limpio = valor.trim();
        for (EstadoChanga e : values()) {
            if (e.valor.equalsIgnoreCase(limpio) || e.name().equalsIgnoreCase(limpio)) {
                return e;
            }
        }
        throw new IllegalArgumentException("Estado de changa desconocido: " + valor);
    }
}

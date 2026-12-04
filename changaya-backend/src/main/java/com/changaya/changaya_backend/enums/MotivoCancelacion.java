package com.changaya.changaya_backend.enums;

/**
 * RF13: motivos predefinidos (obligatorios) para que el changuero cancele una
 * changa que ya tomó. {@link #getTexto()} es lo que se muestra en la app.
 * OTRO exige un detalle escrito.
 */
public enum MotivoCancelacion {
    IMPREVISTO_PERSONAL("Tuve un imprevisto personal"),
    PROBLEMA_DE_SALUD("Tengo un problema de salud"),
    TRABAJO_DISTINTO("El trabajo no es lo que se publicó"),
    CLIENTE_NO_RESPONDE("El cliente no responde"),
    PROBLEMA_CON_CLIENTE("Tuve un problema con el cliente"),
    OTRO("Otro motivo");

    private final String texto;

    MotivoCancelacion(String texto) {
        this.texto = texto;
    }

    public String getTexto() {
        return texto;
    }
}

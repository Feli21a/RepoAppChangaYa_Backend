package com.changaya.changaya_backend.enums;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

/**
 * Guarda EstadoChanga como el texto de siempre (columna changa.estado sigue
 * siendo varchar), para no tener que migrar los datos existentes.
 */
@Converter(autoApply = true)
public class EstadoChangaConverter implements AttributeConverter<EstadoChanga, String> {

    @Override
    public String convertToDatabaseColumn(EstadoChanga estado) {
        return estado != null ? estado.getValor() : null;
    }

    @Override
    public EstadoChanga convertToEntityAttribute(String valor) {
        return EstadoChanga.desdeValor(valor);
    }
}

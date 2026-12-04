package com.changaya.changaya_backend.enums;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import org.junit.jupiter.api.Test;

class EstadoChangaTest {

    private final EstadoChangaConverter converter = new EstadoChangaConverter();

    @Test
    void leeLosTextosQueYaHayEnLaBase() {
        assertEquals(EstadoChanga.ACTIVA, converter.convertToEntityAttribute("ACTIVA"));
        assertEquals(EstadoChanga.PENDIENTE, converter.convertToEntityAttribute("PENDIENTE"));
        assertEquals(EstadoChanga.EN_CURSO, converter.convertToEntityAttribute("EN CURSO"));
        assertEquals(EstadoChanga.FINALIZADA, converter.convertToEntityAttribute("FINALIZADA"));
        assertEquals(EstadoChanga.EXPIRADA, converter.convertToEntityAttribute("EXPIRADA"));
    }

    @Test
    void guardaElMismoTextoDeSiempre() {
        assertEquals("EN CURSO", converter.convertToDatabaseColumn(EstadoChanga.EN_CURSO));
        assertEquals("PENDIENTE_CONFIRMACION",
                converter.convertToDatabaseColumn(EstadoChanga.PENDIENTE_CONFIRMACION));
        assertNull(converter.convertToDatabaseColumn(null));
    }

    @Test
    void aceptaElNombreDelEnumYMinusculas() {
        assertEquals(EstadoChanga.EN_CURSO, EstadoChanga.desdeValor("EN_CURSO"));
        assertEquals(EstadoChanga.EN_CURSO, EstadoChanga.desdeValor(" en curso "));
    }

    @Test
    void rechazaEstadosDesconocidos() {
        assertThrows(IllegalArgumentException.class, () -> EstadoChanga.desdeValor("CUALQUIERA"));
    }
}

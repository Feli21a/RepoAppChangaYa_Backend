package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;

import com.changaya.changaya_backend.validadores.CedulaValidador;

class RegistroValidacionTest {

    private static final String MAYOR = "1/1/1990";

    @Test
    void cedulaConDigitoVerificadorCorrecto() {
        // 1.234.567-2: 1*2+2*9+3*8+4*7+5*6+6*3+7*4 = 148 -> 10 - 8 = 2
        assertTrue(CedulaValidador.validarCedulaUruguaya("1.234.567-2"));
        assertTrue(CedulaValidador.validarCedulaUruguaya("12345672"));
        assertFalse(CedulaValidador.validarCedulaUruguaya("12345673"));
        assertFalse(CedulaValidador.validarCedulaUruguaya("123"));
        assertFalse(CedulaValidador.validarCedulaUruguaya(null));
    }

    @Test
    void devuelveLaCedulaSoloConNumeros() {
        assertEquals("12345672", RegistroServicio.validarDatosPersonales("1.234.567-2", "a@b.com", MAYOR));
    }

    @Test
    void rechazaCedulaInvalida() {
        RuntimeException e = assertThrows(RuntimeException.class,
                () -> RegistroServicio.validarDatosPersonales("12345673", "a@b.com", MAYOR));
        assertEquals("La cédula no es válida.", e.getMessage());
    }

    @Test
    void rechazaCorreoMalEscrito() {
        assertThrows(RuntimeException.class,
                () -> RegistroServicio.validarDatosPersonales("12345672", "ab.com", MAYOR));
        assertThrows(RuntimeException.class,
                () -> RegistroServicio.validarDatosPersonales("12345672", "a@b", MAYOR));
    }

    @Test
    void rechazaMenorDeEdad() {
        LocalDate hace17 = LocalDate.now().minusYears(17);
        String fecha = hace17.getDayOfMonth() + "/" + hace17.getMonthValue() + "/" + hace17.getYear();
        assertThrows(RuntimeException.class,
                () -> RegistroServicio.validarDatosPersonales("12345672", "a@b.com", fecha));
        assertThrows(RuntimeException.class,
                () -> RegistroServicio.validarDatosPersonales("12345672", "a@b.com", "no-es-fecha"));
    }
}

package com.changaya.changaya_backend.controladores;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.changaya.changaya_backend.servicios.UsuarioDelTokenServicio;
import com.changaya.changaya_backend.servicios.ValoracionIAServicio;
import com.changaya.changaya_backend.servicios.ValoracionServicio;

/** El promedio siempre es un número, aunque el usuario no tenga valoraciones. */
class ValoracionControladorPromedioTest {

    private ValoracionServicio valoracionServicio;
    private ValoracionControlador controlador;

    @BeforeEach
    void preparar() {
        valoracionServicio = mock(ValoracionServicio.class);
        controlador = new ValoracionControlador(valoracionServicio, mock(ValoracionIAServicio.class),
                mock(UsuarioDelTokenServicio.class));
    }

    @Test
    void sinValoracionesDevuelveCero() {
        when(valoracionServicio.calcularPromedio(7L)).thenReturn(null);

        assertEquals(0.0, controlador.obtenerPromedio(7L).getBody());
    }

    @Test
    void conValoracionesDevuelveElPromedio() {
        when(valoracionServicio.calcularPromedio(7L)).thenReturn(4.5);

        assertEquals(4.5, controlador.obtenerPromedio(7L).getBody());
    }
}

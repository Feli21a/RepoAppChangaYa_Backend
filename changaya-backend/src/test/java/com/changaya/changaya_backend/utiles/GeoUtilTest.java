package com.changaya.changaya_backend.utiles;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** RF28: distancias y ubicación aproximada. */
class GeoUtilTest {

    @Test
    void unGradoDeLongitudEnElEcuadorSonUnos111Km() {
        assertEquals(111.19, GeoUtil.distanciaKm(0.0, 0.0, 0.0, 1.0), 0.01);
    }

    @Test
    void mismoPuntoEsDistanciaCero() {
        assertEquals(0.0, GeoUtil.distanciaKm(-34.9, -56.16, -34.9, -56.16), 1e-9);
    }

    @Test
    void sinCoordenadasNoHayDistanciaNiRadio() {
        assertNull(GeoUtil.distanciaKm(null, -56.16, -34.9, -56.16));
        assertFalse(GeoUtil.dentroDelRadio(-34.9, -56.16, null, null, 10));
        assertFalse(GeoUtil.dentroDelRadio(-34.9, -56.16, -34.9, -56.16, null));
    }

    @Test
    void coordenadasFueraDeRangoNoSonValidas() {
        assertFalse(GeoUtil.valida(91.0, 0.0));
        assertFalse(GeoUtil.valida(0.0, -181.0));
        assertTrue(GeoUtil.valida(-34.9, -56.16));
    }

    @Test
    void dentroDelRadio() {
        // ~3,8 km entre los dos puntos.
        assertTrue(GeoUtil.dentroDelRadio(-34.9145, -56.1505, -34.9058, -56.1913, 5));
        assertFalse(GeoUtil.dentroDelRadio(-34.9145, -56.1505, -34.9058, -56.1913, 3));
    }

    @Test
    void laAproximadaCaeEnLaGrillaYQuedaCerca() {
        double lat = -34.91234;
        double aprox = GeoUtil.aproximar(lat);
        assertEquals(-34.910, aprox, 1e-9);
        // Nunca a más de media celda (~280 m) del punto real.
        assertTrue(Math.abs(aprox - lat) <= GeoUtil.PASO_APROXIMADO / 2);
        // Siempre igual para el mismo punto.
        assertEquals(aprox, GeoUtil.aproximar(lat));
        assertNull(GeoUtil.aproximar(null));
    }
}

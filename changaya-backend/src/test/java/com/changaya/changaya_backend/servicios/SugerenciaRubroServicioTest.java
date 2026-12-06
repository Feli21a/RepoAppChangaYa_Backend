package com.changaya.changaya_backend.servicios;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import com.changaya.changaya_backend.modelos.Rubro;

/** Sugerencia de rubro por palabras clave, con los 16 rubros de DataInitializer. */
class SugerenciaRubroServicioTest {

    private static final List<Rubro> RUBROS = new ArrayList<>();
    static {
        String[] nombres = { "Electricista", "Plomero", "Pintor", "Jardinero", "Carpintero", "Gasista",
                "Albañil", "Cerrajero", "Técnico en electrodomésticos", "Técnico en informática", "Mudanzas",
                "Limpieza", "Niñera", "Cuidado de adultos mayores", "Peluquero/Estilista", "Cocinero" };
        long id = 1;
        for (String nombre : nombres) {
            RUBROS.add(new Rubro(id++, nombre, ""));
        }
    }

    private static String sugerido(String titulo, String descripcion) {
        Optional<Rubro> r = SugerenciaRubroServicio.sugerir(RUBROS, titulo, descripcion);
        return r.map(Rubro::getNombre).orElse(null);
    }

    @Test
    void casosTipicos() {
        assertEquals("Plomero", sugerido("Arreglar canilla", "Pierde agua en la cocina"));
        assertEquals("Electricista", sugerido("Cambiar enchufes", "Dos tomacorrientes que no andan"));
        assertEquals("Jardinero", sugerido("Cortar el pasto", "Jardín de 50 metros"));
        assertEquals("Pintor", sugerido("Pintar cuarto", "Paredes y techo, 12 m2"));
        assertEquals("Albañil", sugerido("Humedad en la pared", "Hay que picar y revocar"));
        assertEquals("Niñera", sugerido("Cuidar a mis hijos", "Dos niños, viernes de noche"));
        assertEquals("Técnico en informática", sugerido("Formatear notebook", "Tiene virus"));
        assertEquals("Mudanzas", sugerido("Flete chico", "Mudanza de un monoambiente"));
        assertEquals("Peluquero/Estilista", sugerido("Corte de pelo a domicilio", ""));
    }

    @Test
    void ignoraTildesYMayusculas() {
        assertEquals("Albañil", sugerido("ALBAÑIL para baño", ""));
        assertEquals("Plomero", sugerido("Se tapó el caño", "Destapar cañería"));
    }

    @Test
    void sinPistasOAmbiguoNoSugiere() {
        assertEquals(null, sugerido("Necesito ayuda", "Es urgente, por favor"));
        assertEquals(null, sugerido("", null));
        // Una sola palabra en la descripción no alcanza (puntaje 1).
        assertEquals(null, sugerido("Trabajo en casa", "Algo con la luz"));
        // Empate entre dos rubros: mejor no sugerir.
        assertEquals(null, sugerido("Pintar y revocar", ""));
    }

    @Test
    void elTituloPesaMasQueLaDescripcion() {
        assertEquals("Pintor", sugerido("Pintar la reja", "Está al lado del jardín"));
    }

    @Test
    void unRubroNuevoSinListaUsaSuNombre() {
        List<Rubro> conNuevo = new ArrayList<>(RUBROS);
        conNuevo.add(new Rubro(99L, "Fotógrafo", ""));
        Optional<Rubro> r = SugerenciaRubroServicio.sugerir(conNuevo, "Fotografía para un cumpleaños", "");
        assertTrue(r.isPresent());
        assertEquals("Fotógrafo", r.get().getNombre());
    }
}

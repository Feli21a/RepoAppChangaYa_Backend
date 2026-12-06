package com.changaya.changaya_backend.servicios;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;

/**
 * Sugerencia de rubro al publicar una changa, según el título y la
 * descripción. Va debajo del campo "Rubro" ("Parece de Plomero · Usar este
 * rubro"): solo ayuda, nunca elige por el usuario.
 *
 * <p>Por ahora funciona con palabras clave (la IA está apagada:
 * ia.habilitada=false). Para pasar a IA más adelante alcanza con cambiar
 * {@link #sugerir(String, String)}: el endpoint y la app quedan iguales.
 *
 * <p>Cómo puntúa:
 * <ul>
 *   <li>texto sin tildes y en minúsculas, separado en palabras;</li>
 *   <li>cada palabra que coincide con una clave del rubro suma 2 si está en el
 *       título y 1 si está en la descripción;</li>
 *   <li>una clave terminada en "*" es un comienzo de palabra ("pint*" =
 *       pintar, pintura, pintor); sin "*", la palabra tiene que ser igual;</li>
 *   <li>se sugiere el rubro con más puntos si llega a {@link #PUNTAJE_MINIMO}
 *       y no empata con otro. Si no está claro, no se sugiere nada.</li>
 * </ul>
 * Un rubro nuevo que no esté en {@link #CLAVES} usa las palabras de su nombre.
 */
@Service
public class SugerenciaRubroServicio {

    static final int PUNTAJE_MINIMO = 2;

    /** Claves por rubro (nombre normalizado: sin tildes, en minúsculas). */
    static final Map<String, List<String>> CLAVES = Map.ofEntries(
            Map.entry("electricista", List.of("electric*", "enchuf*", "tomacorriente*", "cable*", "luz",
                    "luces", "lampara*", "foco*", "disyuntor*", "tablero*", "termica*", "cortocircuito*",
                    "fusible*", "voltaje*", "aplique*", "ventilador*", "interruptor*")),
            Map.entry("plomero", List.of("plomer*", "canilla*", "grifo*", "cano", "canos", "caneria*",
                    "perdida*", "pierde", "gotea", "goteo", "inodoro*", "sifon*", "desagu*", "destap*",
                    "tapado*", "tapada*", "termotanque*", "calefon*", "bacha*", "ducha*", "sanitari*",
                    "cisterna*", "flexible*", "agua")),
            Map.entry("pintor", List.of("pint*", "barniz*", "enduido*", "lijar", "lijado", "esmalte*",
                    "latex", "rodillo*", "impermeabiliz*")),
            Map.entry("jardinero", List.of("jardin*", "pasto", "cesped", "poda", "podar", "arbol*",
                    "planta*", "maleza*", "yuyo*", "desmalez*", "seto*", "riego", "regar", "maceta*",
                    "bordeadora*", "cortacesped*")),
            Map.entry("carpintero", List.of("carpint*", "madera*", "mueble*", "placard*", "ropero*",
                    "estante*", "repisa*", "mesa", "mesas", "silla*", "cajon*", "bisagra*", "melamin*",
                    "deck", "escritorio*")),
            Map.entry("gasista", List.of("gas", "gasista*", "garrafa*", "supergas", "estufa*",
                    "calefactor*", "monoxido*", "hornalla*")),
            Map.entry("albanil", List.of("albanil*", "revoc*", "ladrillo*", "pared", "paredes", "muro*",
                    "piso", "pisos", "baldosa*", "porcelanato*", "humedad*", "grieta*", "fisura*",
                    "gotera*", "contrapiso*", "hormigon*", "cemento", "reforma*", "refaccion*", "obra")),
            Map.entry("cerrajero", List.of("cerraj*", "cerradura*", "llave", "llaves", "candado*",
                    "blindad*", "picaporte*", "trabada", "trabado")),
            Map.entry("tecnico en electrodomesticos", List.of("electrodomestico*", "heladera*",
                    "lavarropa*", "secarropa*", "microondas", "lavavajilla*", "horno*", "freezer",
                    "acondicionado*", "split")),
            Map.entry("tecnico en informatica", List.of("informatic*", "computadora*", "pc", "notebook*",
                    "laptop*", "impresora*", "wifi", "internet", "router*", "virus", "formatear",
                    "windows", "software", "monitor*", "teclado*")),
            Map.entry("mudanzas", List.of("mudanza*", "mudar*", "mudo", "flete*", "traslado*",
                    "trasladar*", "camion*", "acarreo*")),
            Map.entry("limpieza", List.of("limpi*", "lavar", "lavado", "aspirar", "vidrios", "ventanas", "planchar",
                    "desinfect*", "barrer", "trapear")),
            Map.entry("ninera", List.of("ninera*", "nino", "ninos", "nina", "ninas", "hijo", "hijos",
                    "hija", "hijas", "bebe", "bebes", "babysitter", "guarderia*")),
            Map.entry("cuidado de adultos mayores", List.of("abuelo*", "abuela*", "anciano*", "adulto*",
                    "geriatric*", "enfermer*", "cuidador*", "postrad*", "dependiente*")),
            Map.entry("peluquero/estilista", List.of("pelo", "cabello*", "peluquer*", "peinado*",
                    "tintura*", "maquillaje*", "maquillar", "barba", "manicur*", "unas", "brushing",
                    "mechas", "estilista*")),
            Map.entry("cocinero", List.of("cocinar", "cocinero*", "comida*", "cena", "cenas", "almuerzo*",
                    "asado*", "chef", "catering", "torta*", "parrill*", "menu", "viandas")));

    private final RubroRepositorio rubroRepositorio;

    public SugerenciaRubroServicio(RubroRepositorio rubroRepositorio) {
        this.rubroRepositorio = rubroRepositorio;
    }

    public Optional<Rubro> sugerir(String titulo, String descripcion) {
        return sugerir(rubroRepositorio.findAll(), titulo, descripcion);
    }

    /** La lógica, sin base de datos (para los tests). */
    static Optional<Rubro> sugerir(List<Rubro> rubros, String titulo, String descripcion) {
        List<String> palabrasTitulo = palabras(titulo);
        List<String> palabrasDescripcion = palabras(descripcion);
        if (palabrasTitulo.isEmpty() && palabrasDescripcion.isEmpty()) {
            return Optional.empty();
        }

        Rubro mejor = null;
        int mejorPuntaje = 0;
        boolean empate = false;
        for (Map.Entry<Rubro, Integer> entrada : puntajes(rubros, titulo, descripcion).entrySet()) {
            Rubro rubro = entrada.getKey();
            int puntaje = entrada.getValue();
            if (puntaje > mejorPuntaje) {
                mejor = rubro;
                mejorPuntaje = puntaje;
                empate = false;
            } else if (puntaje > 0 && puntaje == mejorPuntaje) {
                empate = true;
            }
        }
        if (mejor == null || empate || mejorPuntaje < PUNTAJE_MINIMO) {
            return Optional.empty();
        }
        return Optional.of(mejor);
    }

    /** Puntos de cada rubro (en el orden de la lista). También lo usan las reglas de moderación. */
    static Map<Rubro, Integer> puntajes(List<Rubro> rubros, String titulo, String descripcion) {
        List<String> palabrasTitulo = palabras(titulo);
        List<String> palabrasDescripcion = palabras(descripcion);
        Map<Rubro, Integer> resultado = new LinkedHashMap<>();
        for (Rubro rubro : rubros) {
            List<String> claves = clavesDe(rubro);
            resultado.put(rubro,
                    2 * coincidencias(palabrasTitulo, claves) + coincidencias(palabrasDescripcion, claves));
        }
        return resultado;
    }

    private static List<String> clavesDe(Rubro rubro) {
        List<String> claves = CLAVES.get(normalizar(rubro.getNombre()));
        if (claves != null) {
            return claves;
        }
        // Rubro sin lista propia: las palabras largas de su nombre, como comienzo.
        List<String> propias = new ArrayList<>();
        for (String palabra : palabras(rubro.getNombre())) {
            if (palabra.length() >= 5) {
                propias.add(palabra.substring(0, palabra.length() - 1) + "*");
            }
        }
        return propias;
    }

    static int coincidencias(List<String> palabras, List<String> claves) {
        int total = 0;
        for (String palabra : palabras) {
            for (String clave : claves) {
                boolean coincide = clave.endsWith("*")
                        ? palabra.startsWith(clave.substring(0, clave.length() - 1))
                        : palabra.equals(clave);
                if (coincide) {
                    total++;
                    break; // Una palabra suma una sola vez por rubro.
                }
            }
        }
        return total;
    }

    static String normalizar(String texto) {
        if (texto == null) {
            return "";
        }
        String sinTildes = Normalizer.normalize(texto.toLowerCase(), Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "");
        return sinTildes.trim();
    }

    static List<String> palabras(String texto) {
        return Arrays.stream(normalizar(texto).split("[^a-z0-9]+"))
                .filter(p -> !p.isBlank())
                .toList();
    }
}

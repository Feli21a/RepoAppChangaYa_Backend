package com.changaya.changaya_backend.servicios;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.IA.ErrorIA;
import com.changaya.changaya_backend.DTOs.IA.RespuestaIA;
import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;

/**
 * Reglas de respaldo para validar una changa antes de publicarla, sin IA.
 * Las usa {@link ModeracionServicioIA}:
 * <ul>
 *   <li>con la IA apagada, son la única validación (antes se aprobaba todo);</li>
 *   <li>con la IA prendida van primero, como filtro gratis: lo obvio no llega
 *       a OpenAI;</li>
 *   <li>si OpenAI falla o tarda, quedan ellas en lugar de bloquear.</li>
 * </ul>
 * Frenan lo grosero: insultos y vulgaridades, títulos demasiado cortos y un
 * rubro que claramente no corresponde. Lo sutil (por ejemplo, "lavo los
 * platos" cargado como Jardinero, sin palabras de ningún rubro) solo lo
 * detecta la IA. Responde con el mismo formato que la IA (RespuestaIA), así
 * la app no cambia.
 */
@Service
public class ModeracionReglasServicio {

    static final int LARGO_MINIMO_TITULO = 5;

    /**
     * Insultos, vulgaridades y temas fuera de una changa, sin tildes y en
     * minúsculas. Con "*" al final es un comienzo de palabra.
     */
    static final List<String> PROHIBIDAS = List.of(
            "puto", "puta", "putas", "putos", "putita", "mierda*", "concha", "conchuda*", "pija", "pijas",
            "verga*", "garcha*", "sorete*", "boludo*", "boluda*", "pelotudo*", "pelotuda*", "forro", "forra",
            "carajo", "cagar", "cagada", "caca", "chupame", "chupala", "coger", "cogida*", "pajero*",
            "trolo*", "marica*", "imbecil*", "idiota*", "estupido*", "estupida*", "tarado*", "tarada*",
            "mogolico*", "sexo", "sexual*", "porno*", "desnud*", "droga", "drogas", "cocaina", "marihuana",
            "faso", "sicario*");

    /** Rubros comodín: no se les exige coincidir con las palabras del pedido. */
    private static final List<String> RUBROS_COMODIN = List.of("otros", "otro");

    private final RubroRepositorio rubroRepositorio;

    public ModeracionReglasServicio(RubroRepositorio rubroRepositorio) {
        this.rubroRepositorio = rubroRepositorio;
    }

    public RespuestaIA validar(String titulo, String descripcion, String rubro) {
        return validar(rubroRepositorio.findAll(), titulo, descripcion, rubro);
    }

    /** La lógica, sin base de datos (para los tests). */
    static RespuestaIA validar(List<Rubro> rubros, String titulo, String descripcion, String rubro) {
        List<ErrorIA> errores = new ArrayList<>();

        String tituloLimpio = titulo == null ? "" : titulo.trim();
        if (tituloLimpio.length() < LARGO_MINIMO_TITULO) {
            errores.add(error("titulo", "INVALIDO_CORTO",
                    "El título es muy corto. Contá en pocas palabras qué necesitás."));
        }
        if (tieneProhibidas(titulo)) {
            errores.add(error("titulo", "VULGARIDAD",
                    "El título tiene palabras que no se permiten en ChangaYa."));
        }
        if (tieneProhibidas(descripcion)) {
            errores.add(error("descripcion", "VULGARIDAD",
                    "La descripción tiene palabras que no se permiten en ChangaYa."));
        }

        String otro = rubroQueCorresponde(rubros, titulo, descripcion, rubro);
        if (otro != null) {
            errores.add(error("rubro", "RUBRO_INCORRECTO",
                    "Por lo que escribiste parece de " + otro + ", no de " + rubro
                            + ". Cambiá el rubro o explicá mejor el trabajo."));
        }

        RespuestaIA respuesta = new RespuestaIA();
        respuesta.setValido(errores.isEmpty());
        respuesta.setErrores(errores);
        return respuesta;
    }

    static boolean tieneProhibidas(String texto) {
        return SugerenciaRubroServicio.coincidencias(SugerenciaRubroServicio.palabras(texto), PROHIBIDAS) > 0;
    }

    /**
     * Nombre del rubro que corresponde si el elegido claramente no: el elegido
     * no tiene ni una palabra a favor y otro rubro gana sin empate. Si no está
     * claro, null (no se bloquea por las dudas).
     */
    static String rubroQueCorresponde(List<Rubro> rubros, String titulo, String descripcion, String elegido) {
        String elegidoNormalizado = SugerenciaRubroServicio.normalizar(elegido);
        if (elegidoNormalizado.isEmpty() || RUBROS_COMODIN.contains(elegidoNormalizado)) {
            return null;
        }
        Map<Rubro, Integer> puntajes = SugerenciaRubroServicio.puntajes(rubros, titulo, descripcion);

        Integer puntajeElegido = null;
        Rubro mejor = null;
        int mejorPuntaje = 0;
        boolean empate = false;
        for (Map.Entry<Rubro, Integer> entrada : puntajes.entrySet()) {
            Rubro r = entrada.getKey();
            int puntaje = entrada.getValue();
            if (SugerenciaRubroServicio.normalizar(r.getNombre()).equals(elegidoNormalizado)) {
                puntajeElegido = puntaje;
            }
            if (puntaje > mejorPuntaje) {
                mejor = r;
                mejorPuntaje = puntaje;
                empate = false;
            } else if (puntaje > 0 && puntaje == mejorPuntaje) {
                empate = true;
            }
        }
        boolean elegidoSinPalabras = puntajeElegido != null && puntajeElegido == 0;
        if (elegidoSinPalabras && mejor != null && !empate
                && mejorPuntaje >= SugerenciaRubroServicio.PUNTAJE_MINIMO) {
            return mejor.getNombre();
        }
        return null;
    }

    private static ErrorIA error(String campo, String codigo, String mensaje) {
        ErrorIA e = new ErrorIA();
        e.setCampo(campo);
        e.setCodigo(codigo);
        e.setMensaje(mensaje);
        return e;
    }
}

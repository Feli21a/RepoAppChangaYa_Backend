package com.changaya.changaya_backend.utiles;

/**
 * RF28: cálculos de distancia entre coordenadas (latitud/longitud en grados).
 *
 * <p><b>Para Juan (RF38, rango de geolocalización)</b>: usá {@link #dentroDelRadio}
 * en el listener de {@code ChangaPublicadaEvent}. Las coordenadas salen de:
 * <ul>
 *   <li>la changa: {@code changa.getLatitud()} / {@code changa.getLongitud()}
 *       (el evento solo trae el id: cargá la changa con el repositorio);</li>
 *   <li>el changuero: {@code usuario.getLatitud()} / {@code usuario.getLongitud()},
 *       que la app actualiza sola al abrirse (PUT /api/usuarios/ubicacion);</li>
 *   <li>el radio: {@code configuracion.getRadioGeolocalizacion()} (km, es tuyo).</li>
 * </ul>
 * Cualquiera de las coordenadas puede ser {@code null} (changas viejas, o un
 * usuario que no dio permiso de GPS): {@link #dentroDelRadio} devuelve
 * {@code false} en ese caso; decidí vos si a esos les avisás igual o no.
 * Detalle completo en CAMBIOS.md (repo del front), entrada RF28.
 */
public final class GeoUtil {

    /** Radio medio de la Tierra en km. */
    private static final double RADIO_TIERRA_KM = 6371.0088;

    /**
     * Tamaño de la grilla con la que se aproxima una ubicación (en grados).
     * 0.005° son ~550 m de latitud: alcanza para saber la zona sin dar la casa.
     */
    public static final double PASO_APROXIMADO = 0.005;

    private GeoUtil() {
    }

    /** true si las dos coordenadas existen y son válidas. */
    public static boolean valida(Double latitud, Double longitud) {
        return latitud != null && longitud != null
                && latitud >= -90 && latitud <= 90
                && longitud >= -180 && longitud <= 180;
    }

    /**
     * Distancia en km entre dos puntos (fórmula de Haversine), o {@code null}
     * si falta alguna coordenada.
     */
    public static Double distanciaKm(Double lat1, Double lon1, Double lat2, Double lon2) {
        if (!valida(lat1, lon1) || !valida(lat2, lon2)) {
            return null;
        }
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2))
                * Math.sin(dLon / 2) * Math.sin(dLon / 2);
        return 2 * RADIO_TIERRA_KM * Math.asin(Math.min(1, Math.sqrt(a)));
    }

    /**
     * true si los dos puntos están a {@code radioKm} o menos. Si falta alguna
     * coordenada o el radio, devuelve false.
     */
    public static boolean dentroDelRadio(Double lat1, Double lon1, Double lat2, Double lon2, Number radioKm) {
        Double distancia = distanciaKm(lat1, lon1, lat2, lon2);
        return distancia != null && radioKm != null && distancia <= radioKm.doubleValue();
    }

    /**
     * Coordenada redondeada a la grilla de {@link #PASO_APROXIMADO}: la que se
     * muestra antes de que la changa tenga changuero asignado (RF28). Siempre
     * da lo mismo para el mismo punto, así no se puede "promediar" la real.
     */
    public static Double aproximar(Double grados) {
        if (grados == null) {
            return null;
        }
        double redondeado = Math.round(grados / PASO_APROXIMADO) * PASO_APROXIMADO;
        // Sin ruido de punto flotante (-34.905000000000001 → -34.905).
        return Math.round(redondeado * 1e6) / 1e6;
    }
}

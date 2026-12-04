package com.changaya.changaya_backend.excepciones;

/**
 * Una acción que no se puede hacer por una regla del negocio (por ejemplo,
 * postularse a una changa de un rubro que el changuero no tiene). El mensaje
 * está pensado para mostrarse tal cual en la app.
 *
 * Los controladores que la manejan responden 400 con {"mensaje": "..."}.
 */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}

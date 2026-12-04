package com.changaya.changaya_backend.excepciones;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Reglas del negocio (RF52, RF35, RF51 y siguientes): en cualquier controlador,
 * una ReglaNegocioException se responde 400 con {"mensaje": ...} para que la
 * app lo muestre tal cual. Solo atrapa esta excepción: el resto de los
 * errores siguen como antes.
 */
@RestControllerAdvice
public class ManejadorReglaNegocio {

    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> manejar(ReglaNegocioException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }
}

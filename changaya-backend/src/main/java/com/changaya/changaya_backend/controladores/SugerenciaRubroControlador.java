package com.changaya.changaya_backend.controladores;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.servicios.SugerenciaRubroServicio;

/**
 * Sugerencia de rubro al publicar: GET /api/rubros/sugerencia?titulo=…&descripcion=…
 * Responde 200 con {"idRubro", "nombre"} o 204 si no está claro cuál es.
 * Aparte de RubroControlador para no pisar cambios del resto del equipo.
 */
@RestController
@RequestMapping("/api/rubros")
@CrossOrigin(origins = "*")
public class SugerenciaRubroControlador {

    private final SugerenciaRubroServicio sugerenciaServicio;

    public SugerenciaRubroControlador(SugerenciaRubroServicio sugerenciaServicio) {
        this.sugerenciaServicio = sugerenciaServicio;
    }

    @GetMapping("/sugerencia")
    public ResponseEntity<Map<String, Object>> sugerir(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String descripcion) {
        return sugerenciaServicio.sugerir(titulo, descripcion)
                .map(r -> ResponseEntity.ok(Map.<String, Object>of(
                        "idRubro", r.getIdRubro(),
                        "nombre", r.getNombre())))
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}

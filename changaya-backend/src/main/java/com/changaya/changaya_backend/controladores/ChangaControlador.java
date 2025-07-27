package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.servicios.ChangaServicio;

/**
 * Controlador REST para operaciones relacionadas con changas.
 */
@RestController
@RequestMapping("/api/changas")
@CrossOrigin(origins = "*") 
public class ChangaControlador {

    private final ChangaServicio changaServicio;

    @Autowired
    public ChangaControlador(ChangaServicio changaServicio) {
        this.changaServicio = changaServicio;
    }

    /**
     * Endpoint para registrar una nueva changa.
     *
     * @param dto Objeto con los datos de la changa.
     * @return Respuesta HTTP indicando éxito o error.
     */
    @PostMapping("/registrar")
    public ResponseEntity<String> registrarChanga(@RequestBody RegistroChangaDTO dto) {
        try {
            changaServicio.crearChangaDesdeDTO(dto);
            return ResponseEntity.ok("Changa registrada exitosamente.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error al registrar la changa: " + e.getMessage());
        }
    }
}

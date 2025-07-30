package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.EstadoDisponibilidadDTO;
import com.changaya.changaya_backend.servicios.EstadoDisponibilidadServicio;

@RestController
@RequestMapping("/api/estado-disponibilidad")
public class EstadoDisponibilidadControlador {

    @Autowired
    private EstadoDisponibilidadServicio estadoDisponibilidadServicio;

    // Endpoint para actualizar estado de disponibilidad (Disponible / Changueando)
    @PutMapping("/actualizar")
    public ResponseEntity<EstadoDisponibilidadDTO> cambiarEstadoDisponibilidad(@RequestBody EstadoDisponibilidadDTO dto) {
        EstadoDisponibilidadDTO actualizado = estadoDisponibilidadServicio.cambiarEstadoDisponibilidad(dto);
        return ResponseEntity.ok(actualizado);
    }
}

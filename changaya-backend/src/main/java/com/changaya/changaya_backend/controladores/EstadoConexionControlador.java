package com.changaya.changaya_backend.controladores;

import com.changaya.changaya_backend.DTOs.EstadoConexionDTO;
import com.changaya.changaya_backend.servicios.EstadoConexionServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/estado-conexion")
public class EstadoConexionControlador {

    @Autowired
    private EstadoConexionServicio estadoConexionServicio;

    // Actualizar el estado de conexión (Online / Offline)
    @PutMapping("/actualizar")
    public ResponseEntity<EstadoConexionDTO> cambiarEstadoConexion(@RequestBody EstadoConexionDTO dto) {
        EstadoConexionDTO actualizado = estadoConexionServicio.cambiarEstadoConexion(dto);
        return ResponseEntity.ok(actualizado);
    }
}

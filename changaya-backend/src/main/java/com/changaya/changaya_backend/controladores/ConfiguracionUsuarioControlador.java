package com.changaya.changaya_backend.controladores;

import com.changaya.changaya_backend.DTOs.ConfiguracionUsuarioDTO;
import com.changaya.changaya_backend.servicios.ConfiguracionUsuarioServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/configuracion")
public class ConfiguracionUsuarioControlador {

    @Autowired
    private ConfiguracionUsuarioServicio configuracionUsuarioServicio;

    // OBTENER LA CONF
    @GetMapping("/{idUsuario}")
    public ResponseEntity<?> obtenerConfiguracion(@PathVariable Long idUsuario) {
        try {
            ConfiguracionUsuarioDTO dto = configuracionUsuarioServicio.obtenerConfiguracionPorUsuario(idUsuario);
            return ResponseEntity.ok(dto);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }

    // CAMBIARLA PARA EL FORMULARIO DESPUES EN EL FRONT
    @PutMapping("/actualizar")
    public ResponseEntity<?> actualizarConfiguracion(@RequestBody ConfiguracionUsuarioDTO dto) {
        try {
            ConfiguracionUsuarioDTO actualizado = configuracionUsuarioServicio.actualizarConfiguracion(dto);
            return ResponseEntity.ok(actualizado);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }
}



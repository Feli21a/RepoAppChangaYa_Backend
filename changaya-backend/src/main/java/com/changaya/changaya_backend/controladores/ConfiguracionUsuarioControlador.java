package com.changaya.changaya_backend.controladores;

import com.changaya.changaya_backend.DTOs.ConfiguracionUsuarioDTO;
import com.changaya.changaya_backend.servicios.ConfiguracionUsuarioServicio;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/configuracion")
public class ConfiguracionUsuarioControlador {

    @Autowired
    private ConfiguracionUsuarioServicio configuracionUsuarioServicio;

    // Obtener configuración de notificaciones de un usuario por su ID
    @GetMapping("/{idUsuario}")
    public ResponseEntity<ConfiguracionUsuarioDTO> obtenerConfiguracion(@PathVariable Long idUsuario) {
        ConfiguracionUsuarioDTO dto = configuracionUsuarioServicio.obtenerConfiguracionPorUsuario(idUsuario);
        return ResponseEntity.ok(dto);
    }

    // Actualizar configuración de notificaciones
    @PutMapping("/actualizar")
    public ResponseEntity<ConfiguracionUsuarioDTO> actualizarConfiguracion(@RequestBody ConfiguracionUsuarioDTO dto) {
        ConfiguracionUsuarioDTO actualizado = configuracionUsuarioServicio.actualizarConfiguracion(dto);
        return ResponseEntity.ok(actualizado);
    }
}

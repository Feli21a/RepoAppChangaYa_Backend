package com.changaya.changaya_backend.controladores;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.changaya.changaya_backend.servicios.DistintivoVerificadoServicio;

@RestController
@RequestMapping("/api/distintivo")
public class DistintivoVerificadoControlador {

    @Autowired
    private DistintivoVerificadoServicio distintivoVerificadoServicio;

    //Ver si el usuario esta verificado (Sirve para ponerle el icono)
    @GetMapping("/verificado/{id}")
    public ResponseEntity<?> obtenerEstadoVerificado(@PathVariable Long id) {
        Optional<Boolean> verificado = distintivoVerificadoServicio.esUsuarioVerificado(id);
        if (verificado.isPresent()) {
            Map<String, Object> response = new HashMap<>();
            response.put("usuarioId", id);
            response.put("verificado", verificado.get());
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    //Cambiar el usuario a verificado (Funcion que nos va a servir para cuando verifique ambas cosas el mail y eso)
    @PostMapping("/verificado/{id}")
    public ResponseEntity<?> actualizarEstadoVerificado(
            @PathVariable Long id,
            @RequestBody Map<String, Boolean> payload) {

        Boolean nuevoEstado = payload.get("verificado");
        distintivoVerificadoServicio.actualizarEstadoVerificado(id, nuevoEstado);
        return ResponseEntity.ok().build();
    }
}

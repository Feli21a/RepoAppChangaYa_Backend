package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.changaya.changaya_backend.DTOs.ChangaUbicacionRequestDTO;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.servicios.JWTServicio;

@RestController
@RequestMapping("/api/changas")
@CrossOrigin(origins = "*")
public class ChangaUbicacionControlador {

    @Autowired
    private ChangaRepositorio changaRepositorio;

    @Autowired
    private JWTServicio jwtServicio;

    /**
     * PUT /api/changas/{idChanga}/ubicacion
     * Header: Authorization: Bearer <token>
     * Body: { "latitud": -34.90, "longitud": -56.18 }
     */
    @PutMapping("/{idChanga}/ubicacion")
    public ResponseEntity<?> setUbicacion(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @PathVariable Long idChanga,
            @RequestBody ChangaUbicacionRequestDTO body) {

        // Si querés exigir autenticación:
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body("Token no provisto");
        }
        // Si querés comprobar dueño, acá extraés el email:
        // String email = jwtServicio.extraerEmail(authorization.replace("Bearer ", ""));

        if (body.getLatitud() == null || body.getLongitud() == null) {
            return ResponseEntity.badRequest().body("Latitud/Longitud obligatorias");
        }

        Changa changa = changaRepositorio.findById(idChanga).orElse(null);
        if (changa == null) {
            return ResponseEntity.status(404).body("Changa no encontrada");
        }

        // (Opcional) Verificar que el usuario sea dueño de la changa aquí.

        changa.setLatitud(body.getLatitud());
        changa.setLongitud(body.getLongitud());
        changaRepositorio.save(changa);

        return ResponseEntity.ok().build();
    }
}


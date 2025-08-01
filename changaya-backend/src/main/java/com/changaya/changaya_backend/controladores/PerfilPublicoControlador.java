package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.PerfilPublicoDTO;
import com.changaya.changaya_backend.servicios.PerfilPublicoServicio;

@RestController
@RequestMapping("/api/perfiles")
public class PerfilPublicoControlador {

    @Autowired
    private PerfilPublicoServicio perfilPublicoServicio;

    @GetMapping("/publico/{id}")
    public ResponseEntity<PerfilPublicoDTO> obtenerPerfil(@PathVariable Long id) {
        PerfilPublicoDTO dto = perfilPublicoServicio.obtenerPerfilPublico(id);
        return ResponseEntity.ok(dto);
    }
}

package com.changaya.changaya_backend.controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.UsuarioRegistroDTO;
import com.changaya.changaya_backend.services.UsuarioServicio;

@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    @Autowired
    private UsuarioServicio usuarioServicio;

    @PostMapping("/registrar")
    public ResponseEntity<?> registrar(@RequestBody UsuarioRegistroDTO dto) {
        try {
            usuarioServicio.registrarUsuario(dto);
            return ResponseEntity.ok("Usuario registrado con éxito");
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(ex.getMessage());
        }
    }
}

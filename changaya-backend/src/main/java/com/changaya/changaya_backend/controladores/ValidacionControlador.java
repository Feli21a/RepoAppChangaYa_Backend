package com.changaya.changaya_backend.controladores;

import com.changaya.changaya_backend.DTOs.CedulaRequestDTO;
import com.changaya.changaya_backend.validadores.CedulaValidador;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ValidacionControlador {

    @PostMapping("/validar-cedula")
    public ResponseEntity<?> validarCedula(@RequestBody CedulaRequestDTO request) {
        boolean esValida = CedulaValidador.validarCedulaUruguaya(request.getCedula());
        return ResponseEntity.ok().body("{\"valida\": " + esValida + "}");
    }
}


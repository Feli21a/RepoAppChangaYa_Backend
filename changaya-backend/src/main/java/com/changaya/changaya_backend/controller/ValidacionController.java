package com.changaya.changaya_backend.controller;

import com.changaya.changaya_backend.validation.CedulaValidator;
import com.changaya.changaya_backend.dto.CedulaRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ValidacionController {

    @PostMapping("/validar-cedula")
    public ResponseEntity<?> validarCedula(@RequestBody CedulaRequest request) {
        boolean esValida = CedulaValidator.validarCedulaUruguaya(request.getCedula());
        return ResponseEntity.ok().body("{\"valida\": " + esValida + "}");
    }
}


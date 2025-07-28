package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.modelos.Rubro;
import com.changaya.changaya_backend.repositorios.RubroRepositorio;

@RestController
@RequestMapping("/api/rubros")
@CrossOrigin(origins = "*")
public class RubroControlador {

    @Autowired
    private RubroRepositorio rubroRepositorio;

    @GetMapping
    public ResponseEntity<List<Rubro>> listarRubros() {
        List<Rubro> rubros = rubroRepositorio.findAll();
        return ResponseEntity.ok(rubros);
    }
}

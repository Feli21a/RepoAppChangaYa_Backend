package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.ValoracionRequestDTO;
import com.changaya.changaya_backend.DTOs.ValoracionResponseDTO;
import com.changaya.changaya_backend.servicios.ValoracionServicio;

@RestController
@RequestMapping("/api/valoraciones")
public class ValoracionControlador {

    private final ValoracionServicio valoracionServicio;

    @Autowired
    public ValoracionControlador(ValoracionServicio valoracionServicio) {
        this.valoracionServicio = valoracionServicio;
    }

    @PostMapping
    public ResponseEntity<ValoracionResponseDTO> crearValoracion(@RequestBody ValoracionRequestDTO dto) {
        return ResponseEntity.ok(valoracionServicio.registrarValoracion(dto));
    }

    @GetMapping("/{idUsuario}")
    public ResponseEntity<List<ValoracionResponseDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.obtenerValoracionesDeUsuario(idUsuario));
    }

    @GetMapping("/{idUsuario}/promedio")
    public ResponseEntity<Double> obtenerPromedio(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.calcularPromedio(idUsuario));
    }
}

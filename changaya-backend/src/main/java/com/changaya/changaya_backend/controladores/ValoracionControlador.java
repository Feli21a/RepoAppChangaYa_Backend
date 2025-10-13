package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.IA.PreguntaIARespuestaDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIAResultadoDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIASolicitudDTO;
import com.changaya.changaya_backend.DTOs.ValoracionPendienteDTO;
import com.changaya.changaya_backend.DTOs.ValoracionRequestDTO;
import com.changaya.changaya_backend.DTOs.ValoracionResponseDTO;
import com.changaya.changaya_backend.servicios.ValoracionIAServicio;
import com.changaya.changaya_backend.servicios.ValoracionServicio;

@RestController
@RequestMapping("/api/valoraciones")
@CrossOrigin(origins = "*")
public class ValoracionControlador {

    private final ValoracionServicio valoracionServicio;
    private final ValoracionIAServicio valoracionIAServicio;

    @Autowired
    public ValoracionControlador(ValoracionServicio valoracionServicio, ValoracionIAServicio valoracionIAServicio) {
        this.valoracionServicio = valoracionServicio;
        this.valoracionIAServicio = valoracionIAServicio;
    }

    // === CRUD MANUAL ===
    @PostMapping("/manual")
    public ResponseEntity<ValoracionResponseDTO> crearValoracionManual(@RequestBody ValoracionRequestDTO dto) {
        return ResponseEntity.ok(valoracionServicio.registrarValoracionManual(dto));
    }

    @GetMapping("/{idUsuario}")
    public ResponseEntity<List<ValoracionResponseDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.obtenerValoracionesDeUsuario(idUsuario));
    }

    @GetMapping("/{idUsuario}/promedio")
    public ResponseEntity<Double> obtenerPromedio(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.calcularPromedio(idUsuario));
    }

    @GetMapping("/pendientes/{idUsuario}")
    public ResponseEntity<List<ValoracionPendienteDTO>> obtenerPendientes(
            @PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.obtenerPendientes(idUsuario));
    }

    // === IA ===
    /**
     * Paso 1: Generar preguntas extra si hay puntuaciones negativas.
     */
    @PostMapping("/ia/preguntas-extra")
    public ResponseEntity<PreguntaIARespuestaDTO> generarPreguntasExtra(@RequestBody ValoracionIASolicitudDTO dto) {
        return ResponseEntity.ok(valoracionIAServicio.generarPreguntasExtra(dto));
    }

    /**
     * Paso 2: Obtener resumen final con IA.
     */
    @PostMapping("/ia/resumen")
    public ResponseEntity<ValoracionIAResultadoDTO> generarResumenIA(@RequestBody ValoracionIASolicitudDTO dto) {
        return ResponseEntity.ok(valoracionIAServicio.generarValoracion(dto));
    }

    /**
     * Paso 3: Guardar la valoración en base al resultado IA.
     */
    @PostMapping("/ia/{idEmisor}/{idReceptor}")
    public ResponseEntity<ValoracionResponseDTO> crearValoracionIA(
            @PathVariable Long idEmisor,
            @PathVariable Long idReceptor,
            @RequestBody ValoracionIASolicitudDTO dto) {

        return ResponseEntity.ok(valoracionServicio.registrarValoracionIA(idEmisor, idReceptor, dto));
    }

}

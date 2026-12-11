package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.changaya.changaya_backend.DTOs.IA.PreguntaIARespuestaDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIAResultadoDTO;
import com.changaya.changaya_backend.DTOs.IA.ValoracionIASolicitudDTO;
import com.changaya.changaya_backend.DTOs.ValoracionPendienteDTO;
import com.changaya.changaya_backend.DTOs.ValoracionRequestDTO;
import com.changaya.changaya_backend.DTOs.ValoracionResponseDTO;
import com.changaya.changaya_backend.servicios.ValoracionIAServicio;
import com.changaya.changaya_backend.servicios.UsuarioDelTokenServicio;
import com.changaya.changaya_backend.servicios.ValoracionServicio;

@RestController
@RequestMapping("/api/valoraciones")
@CrossOrigin(origins = "*")
public class ValoracionControlador {

    private final ValoracionServicio valoracionServicio;
    private final ValoracionIAServicio valoracionIAServicio;
    private final UsuarioDelTokenServicio usuarioDelToken;

    @Autowired
    public ValoracionControlador(ValoracionServicio valoracionServicio, ValoracionIAServicio valoracionIAServicio,
            UsuarioDelTokenServicio usuarioDelToken) {
        this.valoracionServicio = valoracionServicio;
        this.valoracionIAServicio = valoracionIAServicio;
        this.usuarioDelToken = usuarioDelToken;
    }

    
    @PostMapping("/manual")
    // RF51: quien valora sale del token, no del body.
    public ResponseEntity<ValoracionResponseDTO> crearValoracionManual(
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody ValoracionRequestDTO dto) {
        dto.setIdEmisor(usuarioDelToken.idUsuario(authorization));
        return ResponseEntity.ok(valoracionServicio.registrarValoracionManual(dto));
    }

    @GetMapping("/{idUsuario}")
    public ResponseEntity<List<ValoracionResponseDTO>> listarPorUsuario(@PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.obtenerValoracionesDeUsuario(idUsuario));
    }

    // Sin valoraciones, AVG da null y la respuesta salía con el cuerpo vacío,
    // que la app no puede leer como número: se responde 0.0. El servicio sigue
    // devolviendo null porque los postulantes lo usan para "Sin valoraciones".
    @GetMapping("/{idUsuario}/promedio")
    public ResponseEntity<Double> obtenerPromedio(@PathVariable Long idUsuario) {
        Double promedio = valoracionServicio.calcularPromedio(idUsuario);
        return ResponseEntity.ok(promedio != null ? promedio : 0.0);
    }

    @GetMapping("/pendientes/{idUsuario}")
    public ResponseEntity<List<ValoracionPendienteDTO>> obtenerPendientes(
            @PathVariable Long idUsuario) {
        return ResponseEntity.ok(valoracionServicio.obtenerPendientes(idUsuario));
    }

   
    @PostMapping("/ia/preguntas-extra")
    public ResponseEntity<PreguntaIARespuestaDTO> generarPreguntasExtra(@RequestBody ValoracionIASolicitudDTO dto) {
        return ResponseEntity.ok(valoracionIAServicio.generarPreguntasExtra(dto));
    }
   
    @PostMapping("/ia/resumen")
    public ResponseEntity<ValoracionIAResultadoDTO> generarResumenIA(@RequestBody ValoracionIASolicitudDTO dto) {
        return ResponseEntity.ok(valoracionIAServicio.generarValoracion(dto));
    }
    
    @PostMapping("/ia/{idEmisor}/{idReceptor}")
    public ResponseEntity<ValoracionResponseDTO> crearValoracionIA(
            @PathVariable Long idEmisor,
            @PathVariable Long idReceptor,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody ValoracionIASolicitudDTO dto) {
        // RF51: el emisor del path tiene que ser el del token (no se valora en nombre de otro).
        Long idDelToken = usuarioDelToken.idUsuario(authorization);
        if (!idDelToken.equals(idEmisor)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "No podés valorar en nombre de otra persona");
        }
        return ResponseEntity.ok(valoracionServicio.registrarValoracionIA(idDelToken, idReceptor, dto));
    }

}

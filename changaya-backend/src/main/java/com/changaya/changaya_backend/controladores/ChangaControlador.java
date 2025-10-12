package com.changaya.changaya_backend.controladores;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.DTOs.PostulacionDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.servicios.ChangaServicio;

/**
 * Controlador REST para operaciones relacionadas con changas.
 */
@RestController
@RequestMapping("/api/changas")
@CrossOrigin(origins = "*")
public class ChangaControlador {

    private final ChangaServicio changaServicio;

    @Autowired
    public ChangaControlador(ChangaServicio changaServicio) {
        this.changaServicio = changaServicio;
    }

    /**
     * Endpoint para registrar una nueva changa.
     *
     * @param dto Objeto con los datos de la changa.
     * @return Respuesta HTTP indicando éxito o error.
     */
    @PostMapping("/registrar")
    public ResponseEntity<String> registrarChanga(@RequestBody RegistroChangaDTO dto) {
        try {
            changaServicio.crearChangaDesdeDTO(dto);
            return ResponseEntity.ok("Changa registrada exitosamente.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error al registrar la changa: " + e.getMessage());
        }
    }

    /**
     * Endpoint para explorar changas activas, ordenadas por tipo y fecha.
     *
     * @return Lista de changas disponibles para mostrar al changuero.
     */
    @GetMapping("/explorar")
    public ResponseEntity<List<ChangaResumenDTO>> explorarChangas(
            @RequestParam(required = false) String rubro,
            @RequestParam(required = false) String tipo) {

        List<ChangaResumenDTO> changas = changaServicio.listarChangasParaExploracion(rubro, tipo);
        return ResponseEntity.ok(changas);
    }

    @GetMapping("/detalle/{id}")
    public ResponseEntity<DetalleChangaDTO> obtenerDetalleChanga(@PathVariable Long id) {
        DetalleChangaDTO detalle = changaServicio.obtenerDetalleChanga(id);
        return ResponseEntity.ok(detalle);
    }

    @GetMapping
    public List<ChangaResumenDTO> listarChangas(@RequestParam Map<String, String> filtros) {
        if (filtros.containsKey("idUsuario")) {
            Long idUsuario = Long.parseLong(filtros.get("idUsuario"));
            return changaServicio.listarChangasPorUsuario(idUsuario);
        }
        return changaServicio.listarTodasChangas();
    }

    // NUEVO: aceptar changa express
    @PostMapping("/{idChanga}/express/aceptar/{idChanguero}")
    public ResponseEntity<DetalleChangaDTO> aceptarChangaExpress(
            @PathVariable Long idChanga,
            @PathVariable Long idChanguero) {
        return ResponseEntity.ok(
                changaServicio.aceptarChangaExpress(idChanga, idChanguero)
        );
    }

    // ✅ Postularse a una changa tradicional
    @PostMapping("/{idChanga}/tradicional/postular/{idUsuario}")
    public ResponseEntity<String> postularChangaTradicional(
            @PathVariable Long idChanga,
            @PathVariable Long idUsuario) {
        changaServicio.postularChangaTradicional(idChanga, idUsuario);
        return ResponseEntity.ok("Postulación registrada");
    }

    // ✅ Listar postulaciones de una changa tradicional
    @GetMapping("/{idChanga}/tradicional/postulaciones")
    public ResponseEntity<List<PostulacionDTO>> listarPostulaciones(
            @PathVariable Long idChanga) {
        return ResponseEntity.ok(changaServicio.listarPostulaciones(idChanga));
    }

    @GetMapping("/en-curso/{idUsuario}")
    public ResponseEntity<ChangaResumenDTO> obtenerChangaEnCurso(@PathVariable Long idUsuario) {
        List<ChangaResumenDTO> changas = changaServicio.listarChangasPorUsuario(idUsuario);
        return changas.stream()
                .filter(ch -> "EN CURSO".equalsIgnoreCase(ch.getEstado()))
                .findFirst()
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.noContent().build());
    }

    @GetMapping("/sugeridas/{idUsuario}")
    public ResponseEntity<List<ChangaResumenDTO>> obtenerChangasSugeridas(
            @PathVariable Long idUsuario) {
        return ResponseEntity.ok(changaServicio.listarChangasSugeridasPorRubros(idUsuario));
    }

    // ✅ Asignar postulante a una changa tradicional
    @PostMapping("/postulaciones/{idPostulacion}/asignar")
    public ResponseEntity<DetalleChangaDTO> asignarPostulante(
            @PathVariable Long idPostulacion) {
        return ResponseEntity.ok(changaServicio.asignarPostulante(idPostulacion));
    }

    @PostMapping("/{idChanga}/tradicional/despostular/{idUsuario}")
    public ResponseEntity<String> despostularChangaTradicional(
            @PathVariable Long idChanga,
            @PathVariable Long idUsuario) {
        changaServicio.despostularChangaTradicional(idChanga, idUsuario);
        return ResponseEntity.ok("Postulación eliminada correctamente");
    }

    @PostMapping("/{idChanga}/iniciar")
    public ResponseEntity<DetalleChangaDTO> iniciarChanga(@PathVariable Long idChanga) {
        return ResponseEntity.ok(changaServicio.iniciarChanga(idChanga));
    }

    @PutMapping("/{idChanga}/editar")
    public ResponseEntity<DetalleChangaDTO> editarChanga(
            @PathVariable Long idChanga,
            @RequestBody RegistroChangaDTO dto) {
        try {
            DetalleChangaDTO changaActualizada = changaServicio.editarChanga(idChanga, dto);
            return ResponseEntity.ok(changaActualizada);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(null);
        }
    }

    @DeleteMapping("/{idChanga}/eliminar")
    public ResponseEntity<String> eliminarChanga(@PathVariable Long idChanga) {
        changaServicio.eliminarChanga(idChanga);
        return ResponseEntity.ok("Changa y dependencias eliminadas correctamente.");
    }

}

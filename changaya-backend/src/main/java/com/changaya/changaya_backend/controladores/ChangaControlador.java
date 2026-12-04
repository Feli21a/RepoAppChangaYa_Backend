package com.changaya.changaya_backend.controladores;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.DTOs.PostulacionDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.servicios.ChangaServicio;
import com.changaya.changaya_backend.servicios.JWTServicio;

import io.jsonwebtoken.Claims;


@RestController
@RequestMapping("/api/changas")
@CrossOrigin(origins = "*")
public class ChangaControlador {

    private final ChangaServicio changaServicio;
    private final JWTServicio jwtServicio;

    @Autowired
    public ChangaControlador(ChangaServicio changaServicio, JWTServicio jwtServicio) {
        this.changaServicio = changaServicio;
        this.jwtServicio = jwtServicio;
    }

    /**
     * Id del usuario que hace el pedido, sacado del token (claim "id").
     *
     * /api/changas/** está en permitAll y el filtro JWT no lo procesa, así
     * que los endpoints nuevos leen el token acá. Sin token válido: 401.
     */
    private Long idUsuarioDelToken(String authorization) {
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Falta el token");
        }
        try {
            Claims claims = jwtServicio.validarTokenYObtenerClaims(authorization.substring(7));
            Number id = claims.get("id", Number.class);
            if (id == null) {
                throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token sin id de usuario");
            }
            return id.longValue();
        } catch (ResponseStatusException e) {
            throw e;
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token inválido");
        }
    }

    // Reglas del negocio (RF52 y siguientes): 400 con un mensaje para mostrar
    // tal cual en la app.
    @ExceptionHandler(ReglaNegocioException.class)
    public ResponseEntity<Map<String, String>> manejarReglaNegocio(ReglaNegocioException e) {
        return ResponseEntity.badRequest().body(Map.of("mensaje", e.getMessage()));
    }

    
    @PostMapping("/registrar")
    public ResponseEntity<String> registrarChanga(@RequestBody RegistroChangaDTO dto) {
        try {
            changaServicio.crearChangaDesdeDTO(dto);
            return ResponseEntity.ok("Changa registrada exitosamente.");
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body("Error al registrar la changa: " + e.getMessage());
        }
    }

    
    //Endpoint para explorar changas activas, ordenadas por tipo y fecha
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


    @PostMapping("/{idChanga}/express/aceptar/{idChanguero}")
    public ResponseEntity<DetalleChangaDTO> aceptarChangaExpress(
            @PathVariable Long idChanga,
            @PathVariable Long idChanguero) {
        return ResponseEntity.ok(
                changaServicio.aceptarChangaExpress(idChanga, idChanguero)
        );
    }

    // Postularse a una changa tradicional
    @PostMapping("/{idChanga}/tradicional/postular/{idUsuario}")
    public ResponseEntity<String> postularChangaTradicional(
            @PathVariable Long idChanga,
            @PathVariable Long idUsuario) {
        changaServicio.postularChangaTradicional(idChanga, idUsuario);
        return ResponseEntity.ok("Postulación registrada");
    }

    // Listar postulaciones de una changa tradicional
    @GetMapping("/{idChanga}/tradicional/postulaciones")
    public ResponseEntity<List<PostulacionDTO>> listarPostulaciones(
            @PathVariable Long idChanga) {
        return ResponseEntity.ok(changaServicio.listarPostulaciones(idChanga));
    }

    @GetMapping("/en-curso/{idUsuario}")
    public ResponseEntity<ChangaResumenDTO> obtenerChangaEnCurso(@PathVariable Long idUsuario) {
        ChangaResumenDTO changa = changaServicio.obtenerChangaEnCurso(idUsuario);
        if (changa != null) {
            return ResponseEntity.ok(changa);
        } else {
            return ResponseEntity.noContent().build();
        }
    }

    @GetMapping("/sugeridas/{idUsuario}")
    public ResponseEntity<List<ChangaResumenDTO>> obtenerChangasSugeridas(
            @PathVariable Long idUsuario) {
        return ResponseEntity.ok(changaServicio.listarChangasSugeridasPorRubros(idUsuario));
    }

    //Asignar postulante a una changa tradicional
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

    // ---------- Finalización con evidencia (RF35) ----------

    /** El changuero asignado la da por terminada con una foto (multipart "evidencia"). */
    @PostMapping(value = "/{idChanga}/finalizar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DetalleChangaDTO> finalizarChanga(
            @PathVariable Long idChanga,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestParam("evidencia") MultipartFile evidencia,
            @RequestParam(value = "comentario", required = false) String comentario) {
        Long idUsuario = idUsuarioDelToken(authorization);
        return ResponseEntity.ok(
                changaServicio.solicitarFinalizacion(idChanga, idUsuario, evidencia, comentario));
    }

    /** El cliente confirma que la changa se hizo: FINALIZADA. */
    @PostMapping("/{idChanga}/confirmar-finalizacion")
    public ResponseEntity<DetalleChangaDTO> confirmarFinalizacion(
            @PathVariable Long idChanga,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Long idUsuario = idUsuarioDelToken(authorization);
        return ResponseEntity.ok(changaServicio.confirmarFinalizacion(idChanga, idUsuario));
    }

    /** El cliente dice que todavía no terminó: vuelve a EN CURSO. */
    @PostMapping("/{idChanga}/rechazar-finalizacion")
    public ResponseEntity<DetalleChangaDTO> rechazarFinalizacion(
            @PathVariable Long idChanga,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Long idUsuario = idUsuarioDelToken(authorization);
        return ResponseEntity.ok(changaServicio.rechazarFinalizacion(idChanga, idUsuario));
    }

    // ---------- Re-publicar (RF54) ----------

    /** El dueño vuelve a publicar una changa EXPIRADA: queda ACTIVA de nuevo. */
    @PostMapping("/{idChanga}/republicar")
    public ResponseEntity<DetalleChangaDTO> republicarChanga(
            @PathVariable Long idChanga,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Long idUsuario = idUsuarioDelToken(authorization);
        return ResponseEntity.ok(changaServicio.republicarChanga(idChanga, idUsuario));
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

package com.changaya.changaya_backend.controladores;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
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

import com.changaya.changaya_backend.DTOs.CancelacionChangaDTO;
import com.changaya.changaya_backend.DTOs.ChangaResumenDTO;
import com.changaya.changaya_backend.DTOs.DetalleChangaDTO;
import com.changaya.changaya_backend.DTOs.PostulacionDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangaDTO;
import com.changaya.changaya_backend.enums.MotivoCancelacion;
import com.changaya.changaya_backend.servicios.ChangaServicio;
import com.changaya.changaya_backend.servicios.UsuarioDelTokenServicio;



@RestController
@RequestMapping("/api/changas")
@CrossOrigin(origins = "*")
public class ChangaControlador {

    private final ChangaServicio changaServicio;
    private final UsuarioDelTokenServicio usuarioDelToken;

    @Autowired
    public ChangaControlador(ChangaServicio changaServicio, UsuarioDelTokenServicio usuarioDelToken) {
        this.changaServicio = changaServicio;
        this.usuarioDelToken = usuarioDelToken;
    }

    // Los endpoints nuevos toman al usuario del token (sin token válido: 401).
    // Las ReglaNegocioException se responden 400 con {"mensaje"} en
    // excepciones/ManejadorReglaNegocio.
    private Long idUsuarioDelToken(String authorization) {
        return usuarioDelToken.idUsuario(authorization);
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

    
    // RF18: rubros=Plomería,Jardinería filtra por varios rubros (exactos).
    // Explorar changas activas. RF28: si llega lat/lon (GPS de la app) o un
    // token de un usuario con ubicación guardada, se ordenan por cercanía y
    // cada una trae distanciaKm; si no, por tipo y fecha como antes.
    @GetMapping("/explorar")
    public ResponseEntity<List<ChangaResumenDTO>> explorarChangas(
            @RequestParam(required = false) String rubro,
            @RequestParam(required = false) List<String> rubros,
            @RequestParam(required = false) String tipo,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {

        double[] ref = changaServicio.puntoDeReferencia(lat, lon, usuarioDelToken.idUsuarioOpcional(authorization));
        List<ChangaResumenDTO> changas = changaServicio.listarChangasParaExploracion(rubro, rubros, tipo, ref);
        return ResponseEntity.ok(changas);
    }

    // RF28: la ubicación exacta solo va al cliente y al changuero asignado
    // (según el token); el resto la recibe aproximada.
    @GetMapping("/detalle/{id}")
    public ResponseEntity<DetalleChangaDTO> obtenerDetalleChanga(
            @PathVariable Long id,
            @RequestParam(required = false) Double lat,
            @RequestParam(required = false) Double lon,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization) {
        Long idUsuario = usuarioDelToken.idUsuarioOpcional(authorization);
        double[] ref = changaServicio.puntoDeReferencia(lat, lon, idUsuario);
        DetalleChangaDTO detalle = changaServicio.obtenerDetalleChangaPara(id, idUsuario, ref);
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

    // ---------- Cancelación por parte del changuero (RF13) ----------

    /** Motivos predefinidos para cancelar: [{"codigo": "...", "texto": "..."}]. */
    @GetMapping("/motivos-cancelacion")
    public List<Map<String, String>> motivosCancelacion() {
        return Arrays.stream(MotivoCancelacion.values())
                .map(m -> Map.of("codigo", m.name(), "texto", m.getTexto()))
                .toList();
    }

    /** El changuero asignado cancela: body {"motivo": "IMPREVISTO_PERSONAL", "detalle": "..."}. */
    @PostMapping("/{idChanga}/cancelar-changuero")
    public ResponseEntity<DetalleChangaDTO> cancelarPorChanguero(
            @PathVariable Long idChanga,
            @RequestHeader(value = HttpHeaders.AUTHORIZATION, required = false) String authorization,
            @RequestBody CancelacionChangaDTO dto) {
        Long idUsuario = idUsuarioDelToken(authorization);
        return ResponseEntity.ok(
                changaServicio.cancelarPorChanguero(idChanga, idUsuario, dto.getMotivo(), dto.getDetalle()));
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

package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.changaya.changaya_backend.DTOs.DescripcionPerfilRequestDTO;
import com.changaya.changaya_backend.DTOs.DescripcionPerfilResponseDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.servicios.JWTServicio;

@RestController
@RequestMapping("/api/usuarios/perfil")
@CrossOrigin(origins = "*")
public class PerfilDescripcionControlador {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private JWTServicio jwtServicio;

    /**
     * PUT /api/usuarios/perfil/descripcion
     * Requiere header Authorization: Bearer <token>
     * Body: { "descripcion": "..." }
     */
    @PutMapping("/descripcion")
    public ResponseEntity<?> actualizarDescripcion(
            @RequestHeader(name = "Authorization", required = false) String authorization,
            @RequestBody DescripcionPerfilRequestDTO request) {
        try {
            // Validar header
            if (authorization == null || !authorization.startsWith("Bearer ")) {
                return ResponseEntity.status(401).body("Token no provisto");
            }

            // Extraer email con el mismo patrón que ya usás en GET /perfil
            String email = jwtServicio.extraerEmail(authorization.replace("Bearer ", ""));
            if (email == null || email.isBlank()) {
                return ResponseEntity.status(401).body("Token inválido");
            }

            // Buscar usuario
            Usuario usuario = usuarioRepositorio.findByEmail(email).orElse(null);
            if (usuario == null) {
                return ResponseEntity.status(404).body("Usuario no encontrado");
            }

            // Normalización defensiva
            String descripcion = request.getDescripcion();
            if (descripcion == null) descripcion = "";
            descripcion = descripcion.trim();
            if (descripcion.length() > 500) {
                descripcion = descripcion.substring(0, 500);
            }

            // Guardar
            usuario.setDescripcionPerfil(descripcion);
            usuarioRepositorio.save(usuario);

            // Respuesta
            return ResponseEntity.ok(new DescripcionPerfilResponseDTO(descripcion));

        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

package com.changaya.changaya_backend.controladores;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.CambioContraseniaDTO;
import com.changaya.changaya_backend.DTOs.LoginDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.DTOs.UsuarioPerfilDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.servicios.AutenticacionServicio;
import com.changaya.changaya_backend.servicios.JWTServicio;
import com.changaya.changaya_backend.servicios.ReenvioVerificacionServicio;
import com.changaya.changaya_backend.servicios.RegistroServicio;
import com.changaya.changaya_backend.servicios.UsuarioServicio;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioControlador {

    @Autowired
    private AutenticacionServicio autenticacionServicio;
    @Autowired
    private UsuarioServicio usuarioServicio;
    @Autowired
    private JWTServicio jwtServicio;
    @Autowired
    private RegistroServicio registroServicio;
    @Autowired
    private UsuarioRepositorio usuarioRepositorio;
    @Autowired
    private PasswordEncoder passwordEncoder;

    // NUEVO: servicio para reenvío de verificación
    @Autowired
    private ReenvioVerificacionServicio reenvioVerificacionServicio;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
        try {
            String token = autenticacionServicio.autenticar(dto);
            return ResponseEntity.ok().body(token);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(e.getMessage());
        }
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok("Sesión cerrada");
    }

    // 👇 acepta el flag verificarAhora para tu modal
    @PostMapping("/registro/cliente")
    public ResponseEntity<?> registrarCliente(
            @RequestBody RegistroClienteDTO dto,
            @RequestParam(name = "verificarAhora", defaultValue = "false") boolean verificarAhora) {
        try {
            String token = registroServicio.registrarUsuario(dto, verificarAhora);
            return ResponseEntity.ok(token);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // 👇 idem changuero
    @PostMapping("/registro/changuero")
    public ResponseEntity<?> registrarChanguero(
            @RequestBody RegistroChangueroDTO dto,
            @RequestParam(name = "verificarAhora", defaultValue = "false") boolean verificarAhora) {
        try {
            String token = registroServicio.registrarChanguero(dto, verificarAhora);
            return ResponseEntity.ok(token);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/perfil")
    public ResponseEntity<?> obtenerPerfil(@RequestHeader("Authorization") String token) {
        try {
            String email = jwtServicio.extraerEmail(token.replace("Bearer ", ""));
            UsuarioPerfilDTO perfil = usuarioServicio.obtenerPerfilPorEmail(email);
            return ResponseEntity.ok(perfil);
        } catch (Exception e) {
            return ResponseEntity.status(404).body(e.getMessage());
        }
    }

    //@GetMapping("/usuarios/{id}/imagen-perfil")
    //public ResponseEntity<String> obtenerUrlImagenPerfil(@PathVariable Long id) {
    //    Usuario usuario = usuarioRepositorio.findById(id)
    //            .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
//
    //    if (usuario.getImagenPerfil() != null) {
    //        return ResponseEntity.ok(usuario.getImagenPerfil().getUrl());
    //    } else {
    //        return ResponseEntity.noContent().build();
    //    }
    //}
    // 🔁 Reenvío de verificación (si el usuario eligió "NO" en el modal y luego quiere verificar)
    @PostMapping("/reenviar-verificacion")
    public ResponseEntity<?> reenviarVerificacion(@RequestParam String email) {
        reenvioVerificacionServicio.reenviar(email);
        return ResponseEntity.ok("Si el usuario no estaba verificado, reenviamos el correo.");
    }

    @GetMapping("/lista")
    public ResponseEntity<List<UsuarioListaDTO>> listarUsuarios() {
        List<UsuarioListaDTO> usuarios = usuarioServicio.obtenerTodos();
        return ResponseEntity.ok(usuarios);
    }

    @PutMapping("/password")
    public ResponseEntity<?> cambiarContrasenia(
            @RequestHeader(name = "Authorization", required = true) String authHeader,
            @RequestBody CambioContraseniaDTO dto) {
        try {
            // Quitar "Bearer "
            String token = authHeader.startsWith("Bearer ") ? authHeader.substring(7) : authHeader;
            // Email viene como subject del token
            String email = jwtServicio.extraerEmail(token);

            Usuario usuario = usuarioRepositorio.findByEmail(email)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

            // Validar contraseña actual
            if (!passwordEncoder.matches(dto.getContrasenaActual(), usuario.getContrasena())) {
                return ResponseEntity.badRequest().body(
                        java.util.Map.of("mensaje", "La contraseña actual no es correcta")
                );
            }

            // Guardar nueva contraseña (encriptada)
            usuario.setContrasena(passwordEncoder.encode(dto.getNuevaContrasenia()));
            usuarioRepositorio.save(usuario);

            return ResponseEntity.ok(java.util.Map.of("mensaje", "Contraseña actualizada"));
        } catch (Exception e) {
            return ResponseEntity.status(401).body(java.util.Map.of("mensaje", "Token inválido o sesión expirada"));
        }
    }

}

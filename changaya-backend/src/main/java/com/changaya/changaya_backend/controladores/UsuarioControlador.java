package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.LoginDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.DTOs.UsuarioPerfilDTO;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.servicios.AutenticacionServicio;
import com.changaya.changaya_backend.servicios.JWTServicio;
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
        // Por ahora, podrías simplemente devolver un 200
        return ResponseEntity.ok("Sesión cerrada");
    }

    @PostMapping("/registro/cliente")
    public ResponseEntity<?> registrarCliente(@RequestBody RegistroClienteDTO dto) {
        try {
            String token = registroServicio.registrarUsuario(dto);
            return ResponseEntity.ok(token); // devolvemos el JWT
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/registro/changuero")
    public ResponseEntity<?> registrarChanguero(@RequestBody RegistroChangueroDTO dto) {
        try {
            String token = registroServicio.registrarChanguero(dto);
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

    @GetMapping("/usuarios/{id}/imagen-perfil")
    public ResponseEntity<String> obtenerUrlImagenPerfil(@PathVariable Long id) {
        Usuario usuario = usuarioRepositorio.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (usuario.getImagenPerfil() != null) {
            return ResponseEntity.ok(usuario.getImagenPerfil().getUrl());
        } else {
            return ResponseEntity.noContent().build();
        }
    }

    // Aquí más adelante se pueden agregar:
    // GET /api/usuarios/{id} (perfil)
    // PUT /api/usuarios/{id} (actualizar datos)
}

package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.LoginDTO;
import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.servicios.AutenticacionServicio;
import com.changaya.changaya_backend.servicios.RegistroServicio;

@RestController
@RequestMapping("/api/usuarios")
@CrossOrigin(origins = "*")
public class UsuarioControlador {

    @Autowired
    private AutenticacionServicio autenticacionServicio;

    @Autowired
    private RegistroServicio registroServicio;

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

    @PostMapping("/registro")
    public String registrarUsuario(@RequestBody RegistroClienteDTO dto) {
        return registroServicio.registrarUsuario(dto);
    }

    @PostMapping("/registro/changuero")
    public String registrarChanguero(@RequestBody RegistroChangueroDTO dto) {
        return registroServicio.registrarChanguero(dto);
    }

    // Aquí más adelante se pueden agregar:
    // GET /api/usuarios/{id} (perfil)
    // PUT /api/usuarios/{id} (actualizar datos)
}

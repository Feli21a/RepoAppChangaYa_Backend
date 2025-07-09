package com.changaya.changaya_backend.controladores;

import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.servicios.RegistroServicio;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") // ajustar según políticas de CORS
public class RegistroControlador {

    @Autowired
    private RegistroServicio registroServicio;

    @PostMapping("/registro")
    public String registrarUsuario(@RequestBody RegistroClienteDTO dto) {
        return registroServicio.registrarUsuario(dto);
    }

    @PostMapping("/registro/changuero")
    public String registrarChanguero(@RequestBody RegistroChangueroDTO dto) {
        return registroServicio.registrarChanguero(dto);
    }

}

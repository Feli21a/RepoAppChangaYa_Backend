package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.RegistroChangueroDTO;
import com.changaya.changaya_backend.DTOs.RegistroClienteDTO;
import com.changaya.changaya_backend.servicios.RegistroServicio;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*") 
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

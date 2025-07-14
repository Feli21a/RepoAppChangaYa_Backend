package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.DTOs.NuevaContrasenia;
import com.changaya.changaya_backend.servicios.RecuperacionServicioContrasenia;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class RecuperacionControladorContrasenia {

    @Autowired
    private RecuperacionServicioContrasenia recuperacionServicio;

    // Paso 1: Iniciar recuperación (envía el correo con el token)
    @PostMapping("/recuperar")
    public String iniciarRecuperacion(@RequestParam String email) {
        return recuperacionServicio.iniciarRecuperacion(email);
    }

    // Paso 2: Actualizar la contraseña usando el token y la nueva contraseña
    @PostMapping("/restablecer/{token}")
public String actualizarContrasenia(@PathVariable String token, @RequestBody NuevaContrasenia nuevaContrasenia) {
    return recuperacionServicio.actualizarContrasenia(token, nuevaContrasenia);
}
}

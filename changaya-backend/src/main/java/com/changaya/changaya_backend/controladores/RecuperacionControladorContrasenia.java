package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    @PostMapping("/recuperar")
    public String iniciarRecuperacion(@RequestParam String email) {
        return recuperacionServicio.iniciarRecuperacion(email);
    }

    // ✅ APP (JSON)
    @PostMapping(value = "/restablecer/{token}", consumes = MediaType.APPLICATION_JSON_VALUE)
    public String actualizarContraseniaJson(@PathVariable String token,
                                            @RequestBody NuevaContrasenia nuevaContrasenia) {
        return recuperacionServicio.actualizarContrasenia(token, nuevaContrasenia);
    }

    // ✅ PÁGINA WEB (FORM: application/x-www-form-urlencoded)
    @PostMapping(value = "/restablecer/{token}", consumes = MediaType.APPLICATION_FORM_URLENCODED_VALUE)
    public ResponseEntity<String> actualizarContraseniaForm(@PathVariable String token,
                                                            @RequestParam String nuevaContrasenia) {
        NuevaContrasenia dto = new NuevaContrasenia();
        dto.setNuevaContrasenia(nuevaContrasenia);
        String msg = recuperacionServicio.actualizarContrasenia(token, dto);
        return ResponseEntity.ok(msg);
    }
}

package com.changaya.changaya_backend.controladores;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.servicios.TokenVerificacionServicio;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class VerificacionControlador {

    @Autowired
    private TokenVerificacionServicio tokenVerificacionService;

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    // en VerificacionControlador
    @GetMapping("/verificar")
    public String verificarCuenta(@RequestParam("token") String token) {
        var tokenVerificacion = tokenVerificacionService.validarToken(token);
        if (tokenVerificacion == null) {
            return "❌ El enlace de verificación es inválido o ha expirado.";
        }

        var usuario = tokenVerificacion.getUsuario();
        if (Boolean.TRUE.equals(usuario.getVerificado())) {
            return "✅ Tu cuenta ya estaba verificada.";
        }

        usuario.setVerificado(true);
        usuarioRepositorio.save(usuario);

        // invalidar token
        tokenVerificacionService.eliminar(tokenVerificacion.getId());

        // opcional: redirigir al front en vez de texto
        // return "redirect:" + frontendUrl + "/verificado?ok=1";
        return "✅ Cuenta verificada correctamente. Ya podés iniciar sesión.";
    }
    

}

package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.changaya.changaya_backend.DTOs.NuevaContrasenia;
import com.changaya.changaya_backend.modelos.TokenRecuperacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.TokenRecuperacionRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

@Service
public class RecuperacionServicioContrasenia {

    @Autowired
    private UsuarioRepositorio usuarioRepositorio;

    @Autowired
    private TokenRecuperacionRepositorio tokenRepo;

    @Autowired
    private CorreoServicio correoServicio;

    @Autowired
    private PasswordEncoder passwordEncoder;

    // 👉 Usamos SOLO el enlace web (clickeable desde PC / cualquier navegador)
    @Value("${app.link.reset-web-base}")
    private String resetWebBase;

    private static final String RESPUESTA_GENERICA =
            "Si el correo existe, enviamos un enlace para restablecer la contraseña.";

    // Paso 1: Generar/actualizar token y enviar correo (respuesta siempre genérica)
    @Transactional
    public String iniciarRecuperacion(String email) {
        Optional<Usuario> optUsuario = usuarioRepositorio.findByEmail(email);

        if (optUsuario.isEmpty()) {
            // No revelar si el correo existe
            return RESPUESTA_GENERICA;
        }

        Usuario usuario = optUsuario.get();

        // Reutilizar token existente o crear uno nuevo
        TokenRecuperacion tokenRec = tokenRepo.findByUsuario(usuario)
                .orElseGet(() -> {
                    TokenRecuperacion t = new TokenRecuperacion();
                    t.setUsuario(usuario);
                    return t;
                });

        String token = UUID.randomUUID().toString();
        tokenRec.setToken(token);
        tokenRec.setFechaExpiracion(LocalDateTime.now().plusHours(24));
        tokenRepo.save(tokenRec);

        // Enlace web: https://changaya.app/restablecer/<token>
        String enlaceWeb = resetWebBase.endsWith("/")
                ? resetWebBase + token
                : resetWebBase + "/" + token;

        String asunto = "Recuperación de contraseña - ChangaYa";
        String cuerpo = "Hola " + usuario.getNombre() + ",\n\n" +
                "Recibimos una solicitud para restablecer tu contraseña.\n" +
                "Hacé clic en el siguiente enlace para establecer una nueva:\n\n" +
                enlaceWeb + "\n\n" +
                "Este enlace es válido por 24 horas.\n\n" +
                "Si no solicitaste este cambio, podés ignorar este mensaje.\n\n" +
                "Saludos,\nEquipo de ChangaYa";

        correoServicio.enviarCorreo(email, asunto, cuerpo);

        return RESPUESTA_GENERICA;
    }

    // Paso 2: Usar el token para cambiar la contraseña
    @Transactional
    public String actualizarContrasenia(String token, NuevaContrasenia nuevaContrasenia) {
        Optional<TokenRecuperacion> tokenOpt = tokenRepo.findByToken(token);

        if (tokenOpt.isEmpty()) {
            return "Token inválido.";
        }

        TokenRecuperacion tokenRecuperacion = tokenOpt.get();

        if (tokenRecuperacion.getFechaExpiracion().isBefore(LocalDateTime.now())) {
            // Limpieza de token expirado
            tokenRepo.delete(tokenRecuperacion);
            return "El token ha expirado.";
        }

        Usuario usuario = tokenRecuperacion.getUsuario();
        usuario.setContrasena(passwordEncoder.encode(nuevaContrasenia.getNuevaContrasenia()));
        usuarioRepositorio.save(usuario);

        // Eliminamos el token para que no pueda reutilizarse
        tokenRepo.delete(tokenRecuperacion);

        return "Contraseña actualizada correctamente.";
    }
}

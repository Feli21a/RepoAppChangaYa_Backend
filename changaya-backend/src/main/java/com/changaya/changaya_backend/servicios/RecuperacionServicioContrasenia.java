package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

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

    // Paso 1: Generar token y enviar correo
    public String iniciarRecuperacion(String email) {
        Optional<Usuario> optUsuario = usuarioRepositorio.findByEmail(email);

        if (optUsuario.isEmpty()) {
            return "No existe una cuenta con ese correo.";
        }

        Usuario usuario = optUsuario.get();
        String token = UUID.randomUUID().toString();
        LocalDateTime expiracion = LocalDateTime.now().plusHours(24);

        // Buscar si ya hay un token existente para este usuario
        Optional<TokenRecuperacion> tokenExistente = tokenRepo.findByUsuario(usuario);

        TokenRecuperacion tokenRec;
        if (tokenExistente.isPresent()) {
            tokenRec = tokenExistente.get();
            tokenRec.setToken(token);
            tokenRec.setFechaExpiracion(expiracion);
        } else {
            tokenRec = new TokenRecuperacion();
            tokenRec.setUsuario(usuario);
            tokenRec.setToken(token);
            tokenRec.setFechaExpiracion(expiracion);
        }

        tokenRepo.save(tokenRec);

        String enlace = "http://localhost:4200/restablecer/" + token;

        String asunto = "Recuperación de contraseña - ChangaYa";
        String cuerpo = "Hola " + usuario.getNombre() + ",\n\n" +
                "Recibimos una solicitud para restablecer tu contraseña.\n" +
                "Hacé clic en el siguiente enlace para establecer una nueva:\n\n" +
                enlace + "\n\n" +
                "Este enlace es válido por 24 horas.\n\n" +
                "Si no solicitaste este cambio, podés ignorar este mensaje.\n\n" +
                "Saludos,\nEquipo de ChangaYa";

        correoServicio.enviarCorreo(email, asunto, cuerpo);

        return "Se ha enviado un correo con instrucciones para restablecer la contraseña.";
    }

    // Paso 2: Usar el token para cambiar la contraseña
    public String actualizarContrasenia(String token, NuevaContrasenia nuevaContrasenia) {
        Optional<TokenRecuperacion> tokenOpt = tokenRepo.findByToken(token);

        if (tokenOpt.isEmpty()) {
            return "Token inválido.";
        }

        TokenRecuperacion tokenRecuperacion = tokenOpt.get();

        if (tokenRecuperacion.getFechaExpiracion().isBefore(LocalDateTime.now())) {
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

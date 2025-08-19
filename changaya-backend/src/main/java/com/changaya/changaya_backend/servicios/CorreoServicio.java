package com.changaya.changaya_backend.servicios;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.modelos.TokenVerificacion;
import com.changaya.changaya_backend.modelos.Usuario;

@Service
public class CorreoServicio {

    private final JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String from;
    @Value("${app.backend.base-url:http://localhost:8080}")
    private String backendBaseUrl;

    public CorreoServicio(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    public void enviarCorreo(String to, String subject, String body) {
        var msg = new SimpleMailMessage();
        msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject(subject);
        msg.setText(body);
        mailSender.send(msg);
    }

    public void enviarCorreoVerificacion(Usuario usuario, TokenVerificacion token) {
        String link = backendBaseUrl + "/api/verificar?token=" + token.getToken();
        String body = """
            Hola %s,

            Gracias por registrarte en ChangaYa.
            Verificá tu cuenta (expira en 24 hs):
            %s

            Si no fuiste vos, ignorá este mensaje.
            """.formatted(usuario.getNombre() != null ? usuario.getNombre() : "usuario", link);
        enviarCorreo(usuario.getEmail(), "Verificá tu cuenta en ChangaYa", body);
    }
}

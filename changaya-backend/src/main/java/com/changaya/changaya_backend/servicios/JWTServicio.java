package com.changaya.changaya_backend.servicios;

import java.util.Date;
import java.util.Map;

import javax.crypto.SecretKey;

import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;

@Service
public class JWTServicio {

    // Clave secreta (debería ir en application.properties luego)
    private static final SecretKey SECRET_KEY = Keys.secretKeyFor(SignatureAlgorithm.HS256);

    // Expira en 24 horas
    private static final long EXPIRATION_TIME = 1000 * 60 * 60 * 24;

    public String generarToken(String subject, Map<String, Object> claims) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME))
                .signWith(SECRET_KEY)
                .compact();
    }

    public Claims validarTokenYObtenerClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(SECRET_KEY)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    // === Nuevo método para extraer email (subject) ===
    public String extraerEmail(String token) {
        Claims claims = validarTokenYObtenerClaims(token);
        return claims.getSubject(); // El email guardado como subject
    }

}

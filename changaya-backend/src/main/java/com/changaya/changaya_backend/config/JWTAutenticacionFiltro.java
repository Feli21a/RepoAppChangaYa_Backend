package com.changaya.changaya_backend.config;

import java.io.IOException;
import java.util.Collections;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import com.changaya.changaya_backend.servicios.JWTServicio;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

//Clase para proteger rutas con JWT
// Este filtro intercepta las solicitudes HTTP y verifica el token JWT en el encabezado Authorization.
public class JWTAutenticacionFiltro extends OncePerRequestFilter {

    private final JWTServicio jwtServicio;

    public JWTAutenticacionFiltro(JWTServicio jwtServicio) {
        this.jwtServicio = jwtServicio;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();

        // Lista de rutas públicas que NO deben ser filtradas
        return path.startsWith("/api/usuarios/registro")
                || path.startsWith("/api/usuarios/login")
                || path.startsWith("/api/auth/recuperar")
                || path.startsWith("/api/rubros")
                || path.startsWith("/api/validar-cedula")
                || path.startsWith("/api/changas")
                || path.startsWith("/api/configuracion")
                || path.startsWith("/api/estado-conexion")
                || path.startsWith("/api/perfiles/publico")
                || path.startsWith("/api/imagenes/perfil")
                || path.startsWith("/api/imagenes/portfolio"); // 👈 esta es clave
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain)
            throws ServletException, IOException {

        String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7); // quitar "Bearer "

        try {
            Claims claims = jwtServicio.validarTokenYObtenerClaims(token);
            String username = claims.getSubject();

            if (username != null) {
                UsernamePasswordAuthenticationToken authToken
                        = new UsernamePasswordAuthenticationToken(username, null, Collections.emptyList());

                SecurityContextHolder.getContext().setAuthentication(authToken);
            }

            // ✅ Mostrar ID desde el token sin necesidad de buscar al usuario
            Long usuarioId = claims.get("id", Integer.class).longValue();
            System.out.println("🔐 Token verificado correctamente para usuario ID: " + usuarioId);

        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            return;
        }

        filterChain.doFilter(request, response);
    }
}

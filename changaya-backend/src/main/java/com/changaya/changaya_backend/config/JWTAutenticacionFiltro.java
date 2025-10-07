package com.changaya.changaya_backend.config;

import java.io.IOException;
import java.util.Collections;
import java.util.List;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.AntPathMatcher;
import org.springframework.web.filter.OncePerRequestFilter;

import com.changaya.changaya_backend.servicios.JWTServicio;

import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

// Filtro JWT que ignora rutas públicas y NO corta con 401 si el token es inválido.
// Deja que Spring Security maneje el 401/403 en rutas protegidas.
public class JWTAutenticacionFiltro extends OncePerRequestFilter {

    private final JWTServicio jwtServicio;

    public JWTAutenticacionFiltro(JWTServicio jwtServicio) {
        this.jwtServicio = jwtServicio;
    }

    // Patrones públicos (coinciden con tu SecurityConfig)
    private static final List<String> PUBLIC_PATHS = List.of(
            "/restablecer",
            "/restablecer/**",
            "/api/auth/recuperar",
            "/api/auth/restablecer/**",
            "/api/usuarios/registro/**",
            "/api/usuarios/login",
            "/api/usuarios/reenviar-verificacion",
            "/api/usuarios/perfil",
            "/api/rubros/**",
            "/api/changas/**",
            "/api/validar-cedula",
            "/api/configuracion/**",
            "/api/distintivo/verificado/**",
            "/api/estado-conexion/**",
            "/api/estado-disponibilidad/actualizar",
            "/api/perfiles/publico/**",
            "/api/imagenes/portfolio/**",
            "/api/imagenes/perfil/**",
            "/api/verificar",
            "/api/chats/**", // ✅ agregado
            "/ws/**" // ✅ agregado para WebSocket
    );

    private final AntPathMatcher matcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        final String path = request.getRequestURI();

        // Ignorar preflight CORS
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // /api/usuarios/perfil solo público para GET
        if ("/api/usuarios/perfil".equals(path) && !"GET".equalsIgnoreCase(request.getMethod())) {
            return false; // otros métodos sí se filtran
        }

        for (String p : PUBLIC_PATHS) {
            if (matcher.match(p, path)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Sin Authorization → dejar pasar (Security decidirá si requiere auth)
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        final String token = authHeader.substring(7);

        try {
            Claims claims = jwtServicio.validarTokenYObtenerClaims(token);
            String username = claims.getSubject();

            if (username != null) {
                var auth = new UsernamePasswordAuthenticationToken(
                        username, null, Collections.emptyList());
                SecurityContextHolder.getContext().setAuthentication(auth);
            }

            // Evitar ClassCast (Integer vs Long)
            Number idNum = claims.get("id", Number.class);
            if (idNum != null) {
                System.out.println("🔐 Token verificado para usuario ID: " + idNum.longValue());
            }
            
            System.out.println("🧩 Filtro JWT interceptando: " + request.getRequestURI());


            chain.doFilter(request, response); // seguir cadena

        } catch (Exception ex) {
            // Token inválido: limpiar contexto y dejar continuar.
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
        }
    }
}

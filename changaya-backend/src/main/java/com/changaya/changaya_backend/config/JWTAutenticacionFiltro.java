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
        "/restablecer/**",                     // página HTML del reseteo
        "/api/auth/recuperar",                 // enviar correo
        "/api/auth/restablecer/**",            // POST del formulario
        "/api/usuarios/registro/**",
        "/api/usuarios/login",
        "/api/usuarios/reenviar-verificacion",
        "/api/usuarios/perfil",                // lo necesitás público
        "/api/rubros/**",
        "/api/changas/**",
        "/api/validar-cedula",
        "/api/configuracion/**",
        "/api/distintivo/verificado/**",
        "/api/estado-conexion/**",
        "/api/estado-disponibilidad/actualizar",
        "/api/perfiles/publico/**",
        "/api/imagenes/porfolio/**",          // ✅ corregido (antes 'porfolio')
        "/api/imagenes/perfil/**",
        "/api/verificar"
    );

    private final AntPathMatcher matcher = new AntPathMatcher();

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        final String path = request.getRequestURI();

        // Si querés que /api/usuarios/perfil sea público SOLO para GET:
        if ("/api/usuarios/perfil".equals(path) && !"GET".equalsIgnoreCase(request.getMethod())) {
            return false; // filtra otros métodos
        }

        for (String p : PUBLIC_PATHS) {
            if (matcher.match(p, path)) return true;
        }
        return false;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain)
            throws ServletException, IOException {

        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);

        // Sin Authorization → dejá pasar (Security decidirá si requiere auth)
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

            // Evitá ClassCast (Integer vs Long) usando Number
            Number idNum = claims.get("id", Number.class);
            if (idNum != null) {
                System.out.println("🔐 Token verificado para usuario ID: " + idNum.longValue());
            }

            // Seguí la cadena (no respondas acá)
            chain.doFilter(request, response);

        } catch (Exception ex) {
            // Token inválido: no seteamos autenticación y dejamos continuar.
            // Las rutas públicas pasarán; las protegidas devolverán 401/403 según config.
            SecurityContextHolder.clearContext();
            chain.doFilter(request, response);
        }
    }
}

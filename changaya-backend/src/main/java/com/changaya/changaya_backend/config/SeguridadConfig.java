package com.changaya.changaya_backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.changaya.changaya_backend.servicios.JWTServicio;

@Configuration
@EnableWebSecurity
public class SeguridadConfig {

    @Autowired
    private JWTServicio jwtServicio;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                // ✅ Endpoints públicos (no requieren autenticación)
                .requestMatchers(
                        "/api/**",
                        "/api/usuarios/registro/**",
                        "/api/usuarios/login",
                        "/api/usuarios/reenviar-verificacion",
                        "/api/auth/recuperar",
                        "/api/auth/restablecer/**",
                        "/api/changas/**",
                        "/api/rubros/**",
                        "/api/configuracion/**",
                        "/api/validar-cedula",
                        "/api/perfiles/publico/**",
                        "/api/imagenes/perfil/**",
                        "/api/imagenes/portfolio/**",
                        "/api/distintivo/verificado/**",
                        "/api/estado-conexion/**",
                        "/api/estado-disponibilidad/actualizar",
                        "/api/chatgpt/**",
                        "/api/valoraciones/**",
                        "/api/chats/**",// 🔓 Chat público (por ahora sin restricción)
                        "/api/chatPostulacion/**", 
                        "/ws/**", // WebSocket handshake
                        "/restablecer/**"
                ).permitAll().requestMatchers("/api/changas/**").permitAll()
                // ✅ Endpoints restringidos a roles (si querés mantenerlo)
                .requestMatchers("/api/valoraciones/ia/**").hasAnyRole("CLIENTE", "CHANGUERO")
                // ✅ GET del perfil público y privado (lo usás en UsuarioServicio)
                .requestMatchers(HttpMethod.GET, "/api/usuarios/perfil").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/perfiles/publico/**").permitAll()
                // ✅ Permitir preflight de CORS
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 🔒 Todo lo demás requiere autenticación
                .anyRequest().authenticated()
                )
                // ✅ Filtro JWT para las rutas protegidas
                .addFilterBefore(new JWTAutenticacionFiltro(jwtServicio), UsernamePasswordAuthenticationFilter.class)
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

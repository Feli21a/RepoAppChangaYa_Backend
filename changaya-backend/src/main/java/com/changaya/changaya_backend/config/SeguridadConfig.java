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
                // 🔓 Endpoints públicos
                .requestMatchers(
                        "/api/usuarios/registro/cliente",
                        "/api/usuarios/registro/changuero",
                        "/api/usuarios/login",
                        "/api/auth/recuperar",
                        "/api/changas/registrar",
                        "/api/changas",
                        "/api/changas/**",
                        "/api/rubros/**",
                        "/api/validar-cedula",
                        "/api/configuracion/**",
                        "/api/distintivo/verificado/**",
                        "/api/estado-conexion/**",
                        "/api/estado-disponibilidad/actualizar",
                        "/api/perfiles/publico/**",
                        "/api/imagenes/portfolio/**",
                        "/api/imagenes/perfil/**",
                        "/api/verificar",
                        "/api/usuarios/reenviar-verificacion",
                        "/restablecer",
                        "/restablecer/**",
                        // ✅ Agregamos el acceso público al endpoint de IA
                        "/api/chatgpt/**",
                        "/api/valoraciones/**",
                        "/api/chats/**",
                        "/ws/**"
                ).permitAll()
                .requestMatchers("/api/valoraciones/ia/**").hasAnyRole("CLIENTE", "CHANGUERO")
                // ✅ perfil público (solo GET)
                .requestMatchers(HttpMethod.GET, "/api/usuarios/perfil").permitAll()
                // ✅ POST del formulario/app para restablecer
                .requestMatchers(HttpMethod.POST, "/api/auth/restablecer/**").permitAll()
                .requestMatchers(HttpMethod.PUT, "/api/chats/**/leidos/**").permitAll() // (Opcional) CORS preflight
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                // 🔒 Todo lo demás requiere autenticación
                .anyRequest().authenticated()
                )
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

package com.changaya.changaya_backend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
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
                .requestMatchers(
                        "/api/usuarios/registro/cliente",
                        "/api/usuarios/registro/changuero",
                        "/api/auth/recuperar",
                        "/api/auth/recuperar/actualizar",
                        "/api/usuarios/login",
                        "/api/usuarios/perfil",
                        "/api/changas/registrar",
                        "/api/changas/changas",
                        "/api/rubros",
                        "/api/validar-cedula",
                        "/api/configuracion/**",
                        "/api/distintivo/verificado/**",
                        "/api/estado-conexion/**",
                        "/api/configuracion/actualizar",
                        "/api/estado-disponibilidad/actualizar",
                        "/api/configuracion/**",
                        "/api/perfiles/publico/**",
                        "/api/changas/explorar/**",
                        "/api/imagenes/portfolio/**",
                        "/api/changas/detalle/**"
                ).permitAll()
                .requestMatchers("/api/imagenes/perfil/**").permitAll()
                // 👈 nuevo
                .anyRequest().authenticated() // ⬅️ solo esta
                )
                .addFilterBefore(new JWTAutenticacionFiltro(jwtServicio), UsernamePasswordAuthenticationFilter.class)
                .formLogin(form -> form.disable())
                .httpBasic(httpBasic -> httpBasic.disable());

        return http.build();
    }

    // 🔒 Bean requerido para encriptar/validar contraseñas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}

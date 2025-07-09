package com.changaya.changaya_backend.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.TokenVerificacion;

public interface TokenVerificacionRepositorio extends JpaRepository<TokenVerificacion, Long> {
    Optional<TokenVerificacion> findByToken(String token);
}

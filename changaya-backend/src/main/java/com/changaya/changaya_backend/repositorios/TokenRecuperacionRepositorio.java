package com.changaya.changaya_backend.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.TokenRecuperacion;
import com.changaya.changaya_backend.modelos.Usuario;

public interface TokenRecuperacionRepositorio extends JpaRepository<TokenRecuperacion, Long> {
    Optional<TokenRecuperacion> findByToken(String token);
    Optional<TokenRecuperacion> findByUsuario(Usuario usuario); // 🔧 Método agregado
}

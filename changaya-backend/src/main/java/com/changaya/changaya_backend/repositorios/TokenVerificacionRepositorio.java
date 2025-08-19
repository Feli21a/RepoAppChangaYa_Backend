package com.changaya.changaya_backend.repositorios;

import java.time.LocalDateTime;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.changaya.changaya_backend.modelos.TokenVerificacion;

import jakarta.transaction.Transactional;

public interface TokenVerificacionRepositorio extends JpaRepository<TokenVerificacion, Long> {

    Optional<TokenVerificacion> findByToken(String token);

    @Modifying
    @Transactional
    @Query("delete from TokenVerificacion t where t.usuario.id = :usuarioId")
    void deleteByUsuarioId(@Param("usuarioId") Long usuarioId);

    @Modifying
    @Transactional
    void deleteByFechaExpiracionBefore(LocalDateTime fecha);
}

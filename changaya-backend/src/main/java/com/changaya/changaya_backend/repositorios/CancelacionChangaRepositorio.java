package com.changaya.changaya_backend.repositorios;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.changaya.changaya_backend.modelos.CancelacionChanga;

@Repository
public interface CancelacionChangaRepositorio extends JpaRepository<CancelacionChanga, Long> {

    // RF13: si este changuero ya canceló esta changa (no la puede volver a tomar).
    boolean existsByChanga_IdChangaAndChanguero_IdUsuario(Long idChanga, Long idChanguero);

    long countByChanguero_IdUsuario(Long idChanguero);
}

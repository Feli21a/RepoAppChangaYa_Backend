package com.changaya.changaya_backend.repositorios;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.changaya.changaya_backend.modelos.PerfilPublico;

public interface PerfilPublicoRepositorio extends JpaRepository<PerfilPublico, Long> {

    Optional<PerfilPublico> findByUsuarioIdUsuario(Long idUsuario);
}

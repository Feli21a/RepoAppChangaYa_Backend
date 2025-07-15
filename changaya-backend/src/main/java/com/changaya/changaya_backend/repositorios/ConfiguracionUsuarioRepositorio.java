package com.changaya.changaya_backend.repositorios;

import com.changaya.changaya_backend.modelos.ConfiguracionUsuario;
import com.changaya.changaya_backend.modelos.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConfiguracionUsuarioRepositorio extends JpaRepository<ConfiguracionUsuario, Long> {
    // Buscar configuración por usuario (entidad)
    Optional<ConfiguracionUsuario> findByUsuario(Usuario usuario);

    // O buscar por ID del usuario directamente
    Optional<ConfiguracionUsuario> findByUsuarioIdUsuario(Long idUsuario);
}


package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.changaya.changaya_backend.modelos.Changa;

@Repository
public interface ChangaRepositorio extends JpaRepository<Changa, Long> {

    List<Changa> findByUsuarioIdUsuario(Long idUsuario);

    List<Changa> findByTipoChanga(String tipoChanga);

    List<Changa> findByEstado(String estado);

    List<Changa> findByUsuarioIdUsuarioAndEstado(Long idUsuario, String estado);

    List<Changa> findByEstadoOrderByTipoChangaAscFechaCreacionDesc(String estado);
    

    // 🔹 Nuevo: filtrar por estado, rubro y tipo
    List<Changa> findByEstadoAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
            String estado, String rubro, String tipoChanga
    );
}

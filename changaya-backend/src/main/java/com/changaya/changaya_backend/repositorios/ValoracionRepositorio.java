package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.changaya.changaya_backend.modelos.Valoracion;

public interface ValoracionRepositorio extends JpaRepository<Valoracion, Long> {

    List<Valoracion> findByReceptorIdUsuario(Long idUsuario);

    @Query("SELECT AVG(v.puntuacion) FROM Valoracion v WHERE v.receptor.idUsuario = :idUsuario")
    Double calcularPromedioPorUsuario(@Param("idUsuario") Long idUsuario);

    @Query("""
SELECT COUNT(v) > 0 FROM Valoracion v
WHERE v.changa.idChanga = :idChanga
AND v.emisor.idUsuario = :idEmisor
AND v.receptor.idUsuario = :idReceptor
""")
    boolean existeValoracionEntreUsuarios(
            @Param("idChanga") Long idChanga,
            @Param("idEmisor") Long idEmisor,
            @Param("idReceptor") Long idReceptor);

}

package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.changaya.changaya_backend.modelos.Changa;

@Repository
public interface ChangaRepositorio extends JpaRepository<Changa, Long> {

    List<Changa> findByUsuarioIdUsuario(Long idUsuario);

    //Buscar changas por estado
    List<Changa> findDistinctByEstadoOrderByTipoChangaAscFechaCreacionDesc(String estado);

    List<Changa> findByTipoChanga(String tipoChanga);

    List<Changa> findByEstado(String estado);

    List<Changa> findByUsuarioIdUsuarioAndEstado(Long idUsuario, String estado);

    //filtrar por estado + rubro + tipo
    List<Changa> findDistinctByEstadoInAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
            List<String> estados, String rubro, String tipoChanga
    );

    @Query("""
    SELECT c FROM Changa c
    WHERE c.estado IN ('EN CURSO')
    AND (c.usuario.idUsuario = :idUsuario OR c.changueroAsignado.idUsuario = :idUsuario)
    """)
    List<Changa> findChangasActivasPorUsuario(@Param("idUsuario") Long idUsuario);

    List<Changa> findDistinctByEstadoInAndRubro_NombreInAndUsuario_IdUsuarioNot(
            List<String> estados,
            List<String> nombresRubros,
            Long idUsuario);

    @Query("""
SELECT c FROM Changa c
WHERE c.estado = 'FINALIZADA'
AND (c.usuario.idUsuario = :idUsuario OR c.changueroAsignado.idUsuario = :idUsuario)
""")
    List<Changa> findChangasFinalizadasRelacionadas(@Param("idUsuario") Long idUsuario);

    // Estadísticas del perfil (EstadisticasPerfilServicio): changas que hizo
    // un changuero y changas que contrató un cliente, en un estado dado.
    long countByChangueroAsignado_IdUsuarioAndEstado(Long idUsuario, String estado);

    long countByUsuario_IdUsuarioAndEstado(Long idUsuario, String estado);

}

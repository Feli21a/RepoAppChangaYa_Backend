package com.changaya.changaya_backend.repositorios;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.modelos.Changa;

@Repository
public interface ChangaRepositorio extends JpaRepository<Changa, Long> {

    List<Changa> findByUsuarioIdUsuario(Long idUsuario);

    //Buscar changas por estado
    List<Changa> findDistinctByEstadoOrderByTipoChangaAscFechaCreacionDesc(EstadoChanga estado);

    List<Changa> findByTipoChanga(String tipoChanga);

    List<Changa> findByEstado(EstadoChanga estado);

    List<Changa> findByUsuarioIdUsuarioAndEstado(Long idUsuario, EstadoChanga estado);

    //filtrar por estado + rubro + tipo
    List<Changa> findDistinctByEstadoInAndRubro_NombreContainingIgnoreCaseAndTipoChangaContainingIgnoreCaseOrderByTipoChangaAscFechaCreacionDesc(
            List<EstadoChanga> estados, String rubro, String tipoChanga
    );

    // Changas en marcha de un usuario (como cliente o como changuero): en
    // curso o esperando que el cliente confirme la finalización.
    @Query("""
    SELECT c FROM Changa c
    WHERE c.estado IN :estados
    AND (c.usuario.idUsuario = :idUsuario OR c.changueroAsignado.idUsuario = :idUsuario)
    """)
    List<Changa> findChangasPorUsuarioYEstados(@Param("idUsuario") Long idUsuario,
            @Param("estados") List<EstadoChanga> estados);

    default List<Changa> findChangasActivasPorUsuario(Long idUsuario) {
        return findChangasPorUsuarioYEstados(idUsuario,
                List.of(EstadoChanga.EN_CURSO, EstadoChanga.PENDIENTE_CONFIRMACION));
    }

    List<Changa> findDistinctByEstadoInAndRubro_NombreInAndUsuario_IdUsuarioNot(
            List<EstadoChanga> estados,
            List<String> nombresRubros,
            Long idUsuario);

    default List<Changa> findChangasFinalizadasRelacionadas(Long idUsuario) {
        return findChangasPorUsuarioYEstados(idUsuario, List.of(EstadoChanga.FINALIZADA));
    }

    // Estadísticas del perfil (EstadisticasPerfilServicio): changas que hizo
    // un changuero y changas que contrató un cliente, en un estado dado.
    long countByChangueroAsignado_IdUsuarioAndEstado(Long idUsuario, EstadoChanga estado);

    long countByUsuario_IdUsuarioAndEstado(Long idUsuario, EstadoChanga estado);

}

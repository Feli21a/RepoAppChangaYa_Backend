package com.changaya.changaya_backend.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.changaya.changaya_backend.modelos.Notificacion;

/** RF26: notificaciones de cada usuario. */
@Repository
public interface NotificacionRepositorio extends JpaRepository<Notificacion, Long> {

    /** Las últimas 100, de la más nueva a la más vieja. */
    List<Notificacion> findTop100ByUsuarioDestino_IdUsuarioOrderByFechaCreacionDescIdNotificacionDesc(Long idUsuario);

    long countByUsuarioDestino_IdUsuarioAndLeidaFalse(Long idUsuario);

    /** La notificación sin leer que se actualiza en vez de crear otra (ver {@code referencia}). */
    Optional<Notificacion> findFirstByUsuarioDestino_IdUsuarioAndReferenciaAndLeidaFalseOrderByIdNotificacionDesc(
            Long idUsuario, String referencia);

    Optional<Notificacion> findByIdNotificacionAndUsuarioDestino_IdUsuario(Long idNotificacion, Long idUsuario);

    @Modifying
    @Query("UPDATE Notificacion n SET n.leida = true WHERE n.usuarioDestino.idUsuario = :idUsuario AND n.leida = false")
    int marcarTodasLeidas(@Param("idUsuario") Long idUsuario);
}

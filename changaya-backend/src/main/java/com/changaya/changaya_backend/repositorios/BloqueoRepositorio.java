package com.changaya.changaya_backend.repositorios;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.changaya.changaya_backend.modelos.Bloqueo;

/** RF21. */
public interface BloqueoRepositorio extends JpaRepository<Bloqueo, Long> {

    Optional<Bloqueo> findByBloqueador_IdUsuarioAndBloqueado_IdUsuario(Long idBloqueador, Long idBloqueado);

    boolean existsByBloqueador_IdUsuarioAndBloqueado_IdUsuario(Long idBloqueador, Long idBloqueado);

    /** Los que bloqueó el usuario, del más reciente al más viejo. */
    List<Bloqueo> findByBloqueador_IdUsuarioOrderByFechaBloqueoDesc(Long idBloqueador);

    /** Si alguno de los dos bloqueó al otro. */
    @Query("""
            select count(b) > 0 from Bloqueo b
            where (b.bloqueador.idUsuario = :a and b.bloqueado.idUsuario = :b)
               or (b.bloqueador.idUsuario = :b and b.bloqueado.idUsuario = :a)
            """)
    boolean existeEntre(@Param("a") Long idA, @Param("b") Long idB);
}

package com.changaya.changaya_backend.servicios;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.changaya.changaya_backend.DTOs.UsuarioListaDTO;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Bloqueo;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.BloqueoRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

/**
 * RF21: bloqueo de usuarios.
 *
 * <p>
 * Para los otros módulos (Felipe: postular, aceptar, mandar mensajes) lo único
 * que importa es {@link #estaBloqueado}: si da {@code true}, se corta la acción
 * con {@link #MENSAJE_BLOQUEADO}. Es neutro a propósito: el bloqueado no se
 * entera de quién bloqueó a quién.
 *
 * <p>
 * Bloquear no cancela una changa que ya está en curso entre los dos: rige para
 * lo que pase de ahí en adelante.
 */
@Service
public class BloqueoServicio {

    /** Texto para cortar una acción entre usuarios bloqueados. */
    public static final String MENSAJE_BLOQUEADO = "No podés interactuar con este usuario.";

    private final BloqueoRepositorio bloqueoRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final UsuarioServicio usuarioServicio;

    public BloqueoServicio(BloqueoRepositorio bloqueoRepositorio, UsuarioRepositorio usuarioRepositorio,
            UsuarioServicio usuarioServicio) {
        this.bloqueoRepositorio = bloqueoRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.usuarioServicio = usuarioServicio;
    }

    /**
     * Si alguno de los dos bloqueó al otro. Con un id en null o el mismo usuario
     * dos veces devuelve {@code false}.
     */
    @Transactional(readOnly = true)
    public boolean estaBloqueado(Long idA, Long idB) {
        if (idA == null || idB == null || idA.equals(idB)) {
            return false;
        }
        return bloqueoRepositorio.existeEntre(idA, idB);
    }

    /**
     * Como {@link #estaBloqueado}, pero tira {@link ReglaNegocioException} (400
     * con {@link #MENSAJE_BLOQUEADO}). Pensado para los servicios de Felipe.
     */
    @Transactional(readOnly = true)
    public void verificarNoBloqueados(Long idA, Long idB) {
        if (estaBloqueado(idA, idB)) {
            throw new ReglaNegocioException(MENSAJE_BLOQUEADO);
        }
    }

    /** Si {@code yo} bloqueé a {@code otro} (para mostrar "Bloquear" o "Desbloquear"). */
    @Transactional(readOnly = true)
    public boolean loBloquee(Long yo, Long otro) {
        return bloqueoRepositorio.existsByBloqueador_IdUsuarioAndBloqueado_IdUsuario(yo, otro);
    }

    /** Si ya estaba bloqueado no hace nada. */
    @Transactional
    public void bloquear(Long yo, Long otro) {
        if (Objects.equals(yo, otro)) {
            throw new ReglaNegocioException("No podés bloquearte a vos mismo.");
        }
        if (loBloquee(yo, otro)) {
            return;
        }
        Usuario bloqueador = usuarioRepositorio.findById(yo)
                .orElseThrow(() -> new ReglaNegocioException("No se encontró tu usuario."));
        Usuario bloqueado = usuarioRepositorio.findById(otro)
                .orElseThrow(() -> new ReglaNegocioException("No existe ese usuario."));
        bloqueoRepositorio.save(new Bloqueo(bloqueador, bloqueado));
    }

    /** Si no estaba bloqueado no hace nada. */
    @Transactional
    public void desbloquear(Long yo, Long otro) {
        bloqueoRepositorio.findByBloqueador_IdUsuarioAndBloqueado_IdUsuario(yo, otro)
                .ifPresent(bloqueoRepositorio::delete);
    }

    /** Los usuarios que bloqueé, del más reciente al más viejo. */
    @Transactional(readOnly = true)
    public List<UsuarioListaDTO> listarBloqueados(Long yo) {
        return bloqueoRepositorio.findByBloqueador_IdUsuarioOrderByFechaBloqueoDesc(yo).stream()
                .map(Bloqueo::getBloqueado)
                .map(usuarioServicio::aListaDTO)
                .toList();
    }
}

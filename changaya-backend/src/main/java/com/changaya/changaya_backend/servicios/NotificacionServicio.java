package com.changaya.changaya_backend.servicios;

import java.time.LocalDateTime;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.changaya.changaya_backend.DTOs.NotificacionDTO;
import com.changaya.changaya_backend.DTOs.NotificacionEnVivoDTO;
import com.changaya.changaya_backend.enums.TipoNotificacion;
import com.changaya.changaya_backend.excepciones.ReglaNegocioException;
import com.changaya.changaya_backend.modelos.Notificacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.NotificacionRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

/**
 * RF26: el único lugar que crea notificaciones. Las guarda y las manda en el
 * momento por WebSocket a {@code /topic/notificaciones/{idUsuario}}.
 *
 * RF36 (qué avisos quiere recibir cada uno) y RF39 (no avisar si está offline
 * o changueando) se enchufan en {@link #debeRecibir}, sin tocar a quien llama.
 */
@Service
public class NotificacionServicio {

    private static final Logger log = LoggerFactory.getLogger(NotificacionServicio.class);

    /** Las columnas titulo y mensaje son varchar(255). */
    static final int LARGO_MAXIMO = 255;

    public static final String CANAL = "/topic/notificaciones/";

    private final NotificacionRepositorio notificacionRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final SimpMessagingTemplate mensajeria;

    public NotificacionServicio(NotificacionRepositorio notificacionRepositorio,
            UsuarioRepositorio usuarioRepositorio, SimpMessagingTemplate mensajeria) {
        this.notificacionRepositorio = notificacionRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.mensajeria = mensajeria;
    }

    /** Crea una notificación nueva. */
    @Transactional
    public Notificacion notificar(Long idDestino, TipoNotificacion tipo, String titulo, String mensaje,
            Long idChanga) {
        return notificar(idDestino, tipo, titulo, mensaje, idChanga, null);
    }

    /**
     * Como {@link #notificar(Long, TipoNotificacion, String, String, Long)}, pero
     * si el usuario ya tiene una notificación sin leer con la misma
     * {@code referencia}, la actualiza (texto y fecha) en vez de crear otra.
     *
     * @return la notificación guardada, o null si no se mandó.
     */
    @Transactional
    public Notificacion notificar(Long idDestino, TipoNotificacion tipo, String titulo, String mensaje,
            Long idChanga, String referencia) {
        if (idDestino == null || tipo == null) {
            return null;
        }
        if (!debeRecibir(idDestino, tipo)) {
            return null;
        }

        Notificacion notificacion = referencia == null ? null
                : notificacionRepositorio
                        .findFirstByUsuarioDestino_IdUsuarioAndReferenciaAndLeidaFalseOrderByIdNotificacionDesc(
                                idDestino, referencia)
                        .orElse(null);

        if (notificacion == null) {
            Usuario destino = usuarioRepositorio.findById(idDestino).orElse(null);
            if (destino == null) {
                return null;
            }
            notificacion = new Notificacion();
            notificacion.setUsuarioDestino(destino);
            notificacion.setReferencia(referencia);
        }

        notificacion.setTipo(tipo.name());
        notificacion.setTitulo(recortar(titulo));
        notificacion.setMensaje(recortar(mensaje));
        notificacion.setIdChanga(idChanga);
        notificacion.setLeida(false);
        notificacion.setFechaCreacion(LocalDateTime.now());

        Notificacion guardada = notificacionRepositorio.save(notificacion);
        enviarEnVivo(idDestino, guardada);
        return guardada;
    }

    /**
     * Si a este usuario hay que mandarle este tipo de aviso.
     * Por ahora siempre sí: acá van RF36 (preferencias) y RF39 (estado).
     */
    boolean debeRecibir(Long idUsuario, TipoNotificacion tipo) {
        return true;
    }

    public List<NotificacionDTO> listar(Long idUsuario) {
        return notificacionRepositorio
                .findTop100ByUsuarioDestino_IdUsuarioOrderByFechaCreacionDescIdNotificacionDesc(idUsuario)
                .stream()
                .map(NotificacionDTO::de)
                .toList();
    }

    public long contarNoLeidas(Long idUsuario) {
        return notificacionRepositorio.countByUsuarioDestino_IdUsuarioAndLeidaFalse(idUsuario);
    }

    /** Marca una como leída. Solo su destinatario puede hacerlo. */
    @Transactional
    public NotificacionDTO marcarLeida(Long idUsuario, Long idNotificacion) {
        Notificacion notificacion = notificacionRepositorio
                .findByIdNotificacionAndUsuarioDestino_IdUsuario(idNotificacion, idUsuario)
                .orElseThrow(() -> new ReglaNegocioException("La notificación no existe."));
        if (!notificacion.isLeida()) {
            notificacion.setLeida(true);
            notificacionRepositorio.save(notificacion);
        }
        return NotificacionDTO.de(notificacion);
    }

    /** @return cuántas se marcaron. */
    @Transactional
    public int marcarTodasLeidas(Long idUsuario) {
        return notificacionRepositorio.marcarTodasLeidas(idUsuario);
    }

    /** Si el WebSocket falla, la notificación igual queda guardada: la app la ve al recargar. */
    private void enviarEnVivo(Long idDestino, Notificacion notificacion) {
        try {
            mensajeria.convertAndSend(CANAL + idDestino,
                    new NotificacionEnVivoDTO(NotificacionDTO.de(notificacion), contarNoLeidas(idDestino)));
        } catch (RuntimeException e) {
            log.warn("No se pudo mandar en vivo la notificación {} al usuario {}: {}",
                    notificacion.getIdNotificacion(), idDestino, e.getMessage());
        }
    }

    static String recortar(String texto) {
        if (texto == null) {
            return null;
        }
        return texto.length() <= LARGO_MAXIMO ? texto : texto.substring(0, LARGO_MAXIMO - 1) + "…";
    }
}

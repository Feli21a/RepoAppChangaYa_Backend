package com.changaya.changaya_backend.servicios;

import java.time.format.DateTimeFormatter;
import java.util.Objects;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.TipoNotificacion;
import com.changaya.changaya_backend.eventos.ChangaAsignadaEvent;
import com.changaya.changaya_backend.eventos.ChangaCanceladaPorChangueroEvent;
import com.changaya.changaya_backend.eventos.ChangaEstadoCambiadoEvent;
import com.changaya.changaya_backend.eventos.ChangaExpiradaEvent;
import com.changaya.changaya_backend.eventos.ChangaPublicadaEvent;
import com.changaya.changaya_backend.eventos.FinalizacionAutomaticaEvent;
import com.changaya.changaya_backend.eventos.MensajeEnviadoEvent;
import com.changaya.changaya_backend.eventos.PostulacionCreadaEvent;
import com.changaya.changaya_backend.eventos.PostulacionRetiradaEvent;
import com.changaya.changaya_backend.eventos.RecordatorioConfirmacionEvent;
import com.changaya.changaya_backend.eventos.ValoracionRecibidaEvent;
import com.changaya.changaya_backend.eventos.ValoracionesHabilitadasEvent;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChangaRepositorio;
import com.changaya.changaya_backend.repositorios.ChatPostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.ChatRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRubroRepositorio;
import com.changaya.changaya_backend.repositorios.ValoracionRepositorio;

/**
 * RF26: escucha los eventos del ciclo de vida de la changa (módulo de Felipe,
 * paquete {@code eventos/}) y le avisa a quien corresponda, sin tocar su código.
 *
 * Cada método corre después de que el cambio se guardó (AFTER_COMMIT) y en
 * su propia transacción. También corre si el evento se publicó fuera de una
 * transacción ({@code fallbackExecution}). Si algo falla, se loguea y no
 * afecta la acción que disparó el evento.
 *
 * Para no repetir avisos: los cambios de estado que ya tienen un evento propio
 * (asignada, cancelada, expirada, finalizada) se avisan desde ese evento, y
 * {@link #alCambiarEstado} solo cubre los que no lo tienen.
 *
 * RF21: entre usuarios bloqueados no se avisa lo que hace uno al otro
 * (postulaciones, mensajes, valoraciones, changas nuevas). Lo de una changa ya
 * asignada entre los dos (estados, finalización) se sigue avisando, porque
 * bloquear no la cancela.
 */
@Component
public class NotificacionEventosListener {

    private static final Logger log = LoggerFactory.getLogger(NotificacionEventosListener.class);
    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd/MM 'a las' HH:mm");

    private final NotificacionServicio notificaciones;
    private final ChangaRepositorio changaRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final UsuarioRubroRepositorio usuarioRubroRepositorio;
    private final ValoracionRepositorio valoracionRepositorio;
    private final ChatRepositorio chatRepositorio;
    private final ChatPostulacionRepositorio chatPostulacionRepositorio;
    private final BloqueoServicio bloqueos;

    public NotificacionEventosListener(NotificacionServicio notificaciones, ChangaRepositorio changaRepositorio,
            UsuarioRepositorio usuarioRepositorio, UsuarioRubroRepositorio usuarioRubroRepositorio,
            ValoracionRepositorio valoracionRepositorio, ChatRepositorio chatRepositorio,
            ChatPostulacionRepositorio chatPostulacionRepositorio, BloqueoServicio bloqueos) {
        this.notificaciones = notificaciones;
        this.changaRepositorio = changaRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.usuarioRubroRepositorio = usuarioRubroRepositorio;
        this.valoracionRepositorio = valoracionRepositorio;
        this.chatRepositorio = chatRepositorio;
        this.chatPostulacionRepositorio = chatPostulacionRepositorio;
        this.bloqueos = bloqueos;
    }

    // ---------- Postulaciones ----------

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alPostularse(PostulacionCreadaEvent e) {
        seguro("postulación creada", () -> {
            Changa changa = changa(e.idChanga());
            if (bloqueos.estaBloqueado(idCliente(changa), e.idChanguero())) {
                return;
            }
            notificaciones.notificar(idCliente(changa), TipoNotificacion.POSTULACION_NUEVA,
                    "Nueva postulación",
                    nombre(e.idChanguero()) + " se postuló a «" + changa.getTitulo() + "».",
                    changa.getIdChanga());
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alRetirarPostulacion(PostulacionRetiradaEvent e) {
        seguro("postulación retirada", () -> {
            Changa changa = changa(e.idChanga());
            if (bloqueos.estaBloqueado(idCliente(changa), e.idChanguero())) {
                return;
            }
            notificaciones.notificar(idCliente(changa), TipoNotificacion.POSTULACION_RETIRADA,
                    "Retiraron una postulación",
                    nombre(e.idChanguero()) + " retiró su postulación a «" + changa.getTitulo() + "».",
                    changa.getIdChanga());
        });
    }

    // ---------- Asignación y estados ----------

    /** Express: el changuero la aceptó (se avisa al cliente). Tradicional: el cliente lo eligió (al changuero). */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alAsignar(ChangaAsignadaEvent e) {
        seguro("changa asignada", () -> {
            Changa changa = changa(e.idChanga());
            if ("EXPRESS".equalsIgnoreCase(changa.getTipoChanga())) {
                notificaciones.notificar(e.idCliente(), TipoNotificacion.CHANGA_ASIGNADA,
                        "Aceptaron tu changa",
                        nombre(e.idChanguero()) + " aceptó «" + changa.getTitulo()
                                + "». Coordinen por el chat.",
                        changa.getIdChanga());
            } else {
                notificaciones.notificar(e.idChanguero(), TipoNotificacion.CHANGA_ASIGNADA,
                        "¡Te eligieron!",
                        nombre(e.idCliente()) + " te eligió para «" + changa.getTitulo()
                                + "». Coordinen por el chat.",
                        changa.getIdChanga());
            }
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alCambiarEstado(ChangaEstadoCambiadoEvent e) {
        seguro("cambio de estado", () -> {
            EstadoChanga anterior = e.estadoAnterior();
            EstadoChanga nuevo = e.estadoNuevo();

            if (anterior == EstadoChanga.PENDIENTE && nuevo == EstadoChanga.EN_CURSO) {
                Changa changa = changa(e.idChanga());
                String texto = "«" + changa.getTitulo() + "» ya está en curso.";
                notificaciones.notificar(idCliente(changa), TipoNotificacion.CHANGA_EN_CURSO,
                        "Arrancó la changa", texto, changa.getIdChanga());
                notificaciones.notificar(idChanguero(changa), TipoNotificacion.CHANGA_EN_CURSO,
                        "Arrancó la changa", texto, changa.getIdChanga());

            } else if (anterior == EstadoChanga.EN_CURSO && nuevo == EstadoChanga.PENDIENTE_CONFIRMACION) {
                Changa changa = changa(e.idChanga());
                notificaciones.notificar(idCliente(changa), TipoNotificacion.FINALIZACION_SOLICITADA,
                        "Confirmá que terminó",
                        nombre(changa.getChangueroAsignado()) + " dio por terminada «" + changa.getTitulo()
                                + "». Revisá la foto y confirmalo.",
                        changa.getIdChanga());

            } else if (anterior == EstadoChanga.PENDIENTE_CONFIRMACION && nuevo == EstadoChanga.EN_CURSO) {
                Changa changa = changa(e.idChanga());
                notificaciones.notificar(idChanguero(changa), TipoNotificacion.FINALIZACION_RECHAZADA,
                        "Todavía no terminó",
                        nombre(changa.getUsuario()) + " indicó que «" + changa.getTitulo()
                                + "» todavía no terminó.",
                        changa.getIdChanga());
            }
            // El resto (ACTIVA, PENDIENTE, EXPIRADA, FINALIZADA) se avisa desde su propio evento.
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alCancelarChanguero(ChangaCanceladaPorChangueroEvent e) {
        seguro("cancelación del changuero", () -> {
            Changa changa = changa(e.idChanga());
            String motivo = e.motivo() != null ? ": " + e.motivo().getTexto().toLowerCase() : "";
            notificaciones.notificar(e.idCliente(), TipoNotificacion.CHANGA_CANCELADA,
                    "Cancelaron tu changa",
                    nombre(e.idChanguero()) + " canceló «" + changa.getTitulo() + "»" + motivo
                            + ". Volvió a estar publicada.",
                    changa.getIdChanga());
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alExpirar(ChangaExpiradaEvent e) {
        seguro("changa expirada", () -> {
            Changa changa = changa(e.idChanga());
            notificaciones.notificar(e.idCliente(), TipoNotificacion.CHANGA_EXPIRADA,
                    "Tu changa venció",
                    "Nadie tomó «" + changa.getTitulo() + "» a tiempo. Podés re-publicarla.",
                    changa.getIdChanga());
        });
    }

    // ---------- Finalización y valoraciones ----------

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alRecordarConfirmacion(RecordatorioConfirmacionEvent e) {
        seguro("recordatorio de confirmación", () -> {
            Changa changa = changa(e.idChanga());
            String plazo = e.fechaLimite() != null ? " antes del " + e.fechaLimite().format(FECHA_HORA) : "";
            notificaciones.notificar(e.idCliente(), TipoNotificacion.CONFIRMACION_RECORDATORIO,
                    "Confirmá que terminó",
                    "Confirmá «" + changa.getTitulo() + "»" + plazo + ". Si no, se confirma sola.",
                    changa.getIdChanga());
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alFinalizarSola(FinalizacionAutomaticaEvent e) {
        seguro("finalización automática", () -> {
            Changa changa = changa(e.idChanga());
            String texto = "Pasó el plazo sin respuesta y «" + changa.getTitulo() + "» quedó finalizada.";
            notificaciones.notificar(e.idCliente(), TipoNotificacion.FINALIZACION_AUTOMATICA,
                    "La changa se confirmó sola", texto, changa.getIdChanga());
            notificaciones.notificar(e.idChanguero(), TipoNotificacion.FINALIZACION_AUTOMATICA,
                    "La changa se confirmó sola", texto, changa.getIdChanga());
        });
    }

    /** RF51: al terminar, cada uno puede valorar al otro. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alHabilitarValoraciones(ValoracionesHabilitadasEvent e) {
        seguro("valoraciones habilitadas", () -> {
            Changa changa = changa(e.idChanga());
            String texto = "«" + changa.getTitulo() + "» terminó. Contanos cómo te fue.";
            notificaciones.notificar(e.idCliente(), TipoNotificacion.VALORACION_PENDIENTE,
                    "Valorá a " + nombre(e.idChanguero()), texto, changa.getIdChanga());
            notificaciones.notificar(e.idChanguero(), TipoNotificacion.VALORACION_PENDIENTE,
                    "Valorá a " + nombre(e.idCliente()), texto, changa.getIdChanga());
        });
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alRecibirValoracion(ValoracionRecibidaEvent e) {
        seguro("valoración recibida", () -> valoracionRepositorio.findById(e.idValoracion()).ifPresent(v -> {
            Long idEmisor = v.getEmisor() != null ? v.getEmisor().getIdUsuario() : null;
            if (bloqueos.estaBloqueado(e.idReceptor(), idEmisor)) {
                return;
            }
            Changa changa = v.getChanga();
            String porChanga = changa != null ? " por «" + changa.getTitulo() + "»" : "";
            notificaciones.notificar(e.idReceptor(), TipoNotificacion.VALORACION_RECIBIDA,
                    "Te valoraron",
                    nombre(v.getEmisor()) + " te dio " + v.getPuntuacion() + " ★" + porChanga + ".",
                    changa != null ? changa.getIdChanga() : null);
        }));
    }

    // ---------- Chats ----------

    /** Un solo aviso por chat mientras no se lea: se actualiza con el último mensaje. */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alEnviarMensaje(MensajeEnviadoEvent e) {
        seguro("mensaje enviado", () -> {
            if (e.idReceptor() == null || Objects.equals(e.idReceptor(), e.idEmisor())
                    || bloqueos.estaBloqueado(e.idReceptor(), e.idEmisor())) {
                return;
            }
            boolean esPostulacion = MensajeEnviadoEvent.CHAT_POSTULACION.equals(e.tipoChat());
            Changa changa = esPostulacion
                    ? chatPostulacionRepositorio.findById(e.idChat())
                            .map(c -> c.getPostulacion().getChangaTradicional().getChanga())
                            .orElse(null)
                    : chatRepositorio.findById(e.idChat()).map(c -> c.getChanga()).orElse(null);

            String porChanga = changa != null ? " por «" + changa.getTitulo() + "»" : "";
            notificaciones.notificar(e.idReceptor(), TipoNotificacion.MENSAJE,
                    "Mensaje de " + nombre(e.idEmisor()),
                    "Te escribió" + porChanga + ".",
                    changa != null ? changa.getIdChanga() : null,
                    (esPostulacion ? "CHAT_POSTULACION:" : "CHAT_CHANGA:") + e.idChat());
        });
    }

    // ---------- Changas nuevas ----------

    /**
     * Avisa a los changueros que tienen el rubro de la changa (menos a quien la
     * publicó). RF38 le va a sumar el filtro por radio en km.
     */
    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT, fallbackExecution = true)
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void alPublicar(ChangaPublicadaEvent e) {
        seguro("changa publicada", () -> {
            Changa changa = changa(e.idChanga());
            if (changa.getRubro() == null) {
                return;
            }
            Long idCliente = idCliente(changa);
            String donde = changa.getUbicacion() != null && !changa.getUbicacion().isBlank()
                    ? " en " + changa.getUbicacion()
                    : "";
            String titulo = "Nueva changa de " + changa.getRubro().getNombre();
            String texto = "«" + changa.getTitulo() + "»" + donde + ".";

            usuarioRubroRepositorio.findByIdRubro(changa.getRubro()).stream()
                    .map(ur -> ur.getUsuario())
                    .filter(Objects::nonNull)
                    .map(Usuario::getIdUsuario)
                    .filter(id -> !id.equals(idCliente))
                    .distinct()
                    .filter(id -> !bloqueos.estaBloqueado(id, idCliente)) // RF21
                    .forEach(id -> notificaciones.notificar(id, TipoNotificacion.CHANGA_NUEVA, titulo, texto,
                            changa.getIdChanga()));
        });
    }

    // ---------- Ayudas ----------

    private Changa changa(Long idChanga) {
        return changaRepositorio.findById(idChanga)
                .orElseThrow(() -> new IllegalStateException("No existe la changa " + idChanga));
    }

    private String nombre(Long idUsuario) {
        return idUsuario == null ? "Alguien" : usuarioRepositorio.findById(idUsuario).map(this::nombre)
                .orElse("Alguien");
    }

    private String nombre(Usuario usuario) {
        if (usuario == null) {
            return "Alguien";
        }
        if (usuario.getNombre() != null && !usuario.getNombre().isBlank()) {
            return usuario.getNombre().trim();
        }
        return usuario.getNombreUsuario() != null ? usuario.getNombreUsuario() : "Alguien";
    }

    private static Long idCliente(Changa changa) {
        return changa.getUsuario() != null ? changa.getUsuario().getIdUsuario() : null;
    }

    private static Long idChanguero(Changa changa) {
        return changa.getChangueroAsignado() != null ? changa.getChangueroAsignado().getIdUsuario() : null;
    }

    private void seguro(String que, Runnable accion) {
        try {
            accion.run();
        } catch (RuntimeException ex) {
            log.warn("No se pudo notificar ({}): {}", que, ex.getMessage());
        }
    }
}

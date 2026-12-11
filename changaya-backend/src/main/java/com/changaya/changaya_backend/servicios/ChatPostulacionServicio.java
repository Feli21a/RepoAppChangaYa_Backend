package com.changaya.changaya_backend.servicios;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ChatPostulacionResumenDTO;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.enums.TipoMensaje;
import com.changaya.changaya_backend.eventos.MensajeEnviadoEvent;
import com.changaya.changaya_backend.modelos.ChatPostulacion;
import com.changaya.changaya_backend.modelos.Mensaje;
import com.changaya.changaya_backend.modelos.Postulacion;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChatPostulacionRepositorio;
import com.changaya.changaya_backend.repositorios.MensajeRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ChatPostulacionServicio {

    private final ChatPostulacionRepositorio chatPostulacionRepositorio;
    private final MensajeRepositorio mensajeRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final SimpMessagingTemplate messagingTemplate;

    // Eventos del ciclo de vida (paquete eventos/).
    @Autowired
    private ApplicationEventPublisher eventos;

    // RF21 (módulo de Juan): entre bloqueados no se escribe en el chat de
    // postulación. Null en los tests que arman el servicio a mano.
    @Autowired
    private BloqueoServicio bloqueoServicio;

    public ChatPostulacionServicio(
            ChatPostulacionRepositorio chatPostulacionRepositorio,
            MensajeRepositorio mensajeRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            SimpMessagingTemplate messagingTemplate) {
        this.chatPostulacionRepositorio = chatPostulacionRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.messagingTemplate = messagingTemplate;
    }


    @Transactional
    public ChatPostulacion crearChatPostulacionSiNoExiste(Postulacion postulacion) {
        return chatPostulacionRepositorio.findByPostulacion(postulacion)
                .orElseGet(() -> chatPostulacionRepositorio.save(new ChatPostulacion(postulacion)));
    }

    /* ============================================================
       ENVIAR MENSAJE (WebSocket)
     ============================================================ */
    @Transactional
    public MensajeDTO enviarMensajeWebSocket(Long idChatPostulacion, Long idRemitente, String contenido) {
        ChatPostulacion chatPostulacion = chatPostulacionRepositorio.findById(idChatPostulacion)
                .orElseThrow(() -> new RuntimeException("Chat de postulación no encontrado"));

        if (!chatPostulacion.getActivo()) {
            throw new RuntimeException("El chat de postulación está cerrado.");
        }

        Usuario remitente = usuarioRepositorio.findById(idRemitente)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        if (bloqueoServicio != null) {
            Postulacion postulacion = chatPostulacion.getPostulacion();
            bloqueoServicio.verificarNoBloqueados(
                    postulacion.getChangaTradicional().getChanga().getUsuario().getIdUsuario(),
                    postulacion.getUsuario().getIdUsuario());
        }

        Mensaje mensaje = new Mensaje(chatPostulacion, remitente, contenido, "ENTREGADO");
        mensaje.setTipoMensaje(TipoMensaje.MENSAJE);

        Mensaje guardado = mensajeRepositorio.save(mensaje);

        Usuario clientePostulacion = chatPostulacion.getPostulacion().getChangaTradicional().getChanga().getUsuario();
        Usuario receptor = remitente.getIdUsuario().equals(clientePostulacion.getIdUsuario())
                ? chatPostulacion.getPostulacion().getUsuario()
                : clientePostulacion;
        eventos.publishEvent(new MensajeEnviadoEvent(
                idChatPostulacion, idRemitente, receptor.getIdUsuario(),
                MensajeEnviadoEvent.CHAT_POSTULACION));

        MensajeDTO dto = new MensajeDTO(
                guardado.getIdMensaje(),
                guardado.getRemitente().getIdUsuario(),
                guardado.getContenido(),
                guardado.getFechaEnvio(),
                guardado.getLeido(),
                "POSTULACION",
                guardado.getEstadoEntrega(),
                guardado.getTipoMensaje().name()
        );

        //Notificar a canal de WebSocket específico
        messagingTemplate.convertAndSend("/topic/chatPostulacion/" + idChatPostulacion, dto);

        return dto;
    }

    
       //OBTENER MENSAJES
    public List<MensajeDTO> obtenerMensajes(Long idChatPostulacion) {
        return mensajeRepositorio.findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(idChatPostulacion)
                .stream()
                .map(m -> new MensajeDTO(
                m.getIdMensaje(),
                m.getRemitente().getIdUsuario(),
                m.getContenido(),
                m.getFechaEnvio(),
                m.getLeido(),
                "POSTULACION",
                m.getEstadoEntrega(),
                m.getTipoMensaje() != null ? m.getTipoMensaje().name() : TipoMensaje.MENSAJE.name()
        ))
                .collect(Collectors.toList());
    }

    
    @Transactional
    public void eliminarChatsDePostulaciones(Long idChanga) {
        // Buscar todos los chats de postulaciones relacionadas a la changa tradicional
        List<ChatPostulacion> chats = chatPostulacionRepositorio.findAll().stream()
                .filter(c -> c.getPostulacion().getChangaTradicional().getIdChangaTradicional().equals(idChanga))
                .collect(Collectors.toList());

        chats.forEach(c -> {
            mensajeRepositorio.deleteAll(
                    mensajeRepositorio.findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(c.getIdChatPostulacion())
            );
            chatPostulacionRepositorio.delete(c);
        });
    }

        // Listar chats de postulaciones por usuario
    public List<ChatPostulacionResumenDTO> listarChatsPorUsuario(Long idUsuario) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<ChatPostulacion> chats = chatPostulacionRepositorio.findAll().stream()
                .filter(c -> {
                    Long idCliente = c.getPostulacion().getChangaTradicional().getChanga().getUsuario().getIdUsuario();
                    Long idChanguero = c.getPostulacion().getUsuario().getIdUsuario();
                    return idUsuario.equals(idCliente) || idUsuario.equals(idChanguero);
                })
                .collect(Collectors.toList());

        return chats.stream().map(c -> {
            Usuario changuero = c.getPostulacion().getUsuario();
            Usuario cliente = c.getPostulacion().getChangaTradicional().getChanga().getUsuario();
            Usuario receptor = usuario.getIdUsuario().equals(changuero.getIdUsuario()) ? cliente : changuero;

            Mensaje ultimoMensaje = mensajeRepositorio
                    .findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(c.getIdChatPostulacion())
                    .stream()
                    .reduce((first, second) -> second)
                    .orElse(null);

            return new ChatPostulacionResumenDTO(
                    c.getIdChatPostulacion(),
                    receptor.getNombreUsuario(),
                    receptor.getImagenPerfil() != null ? receptor.getImagenPerfil().getUrl() : null,
                    ultimoMensaje != null ? ultimoMensaje.getContenido() : "",
                    ultimoMensaje != null ? ultimoMensaje.getFechaEnvio() : null,
                    c.getPostulacion().getChangaTradicional().getIdChangaTradicional(),
                    c.getPostulacion().getChangaTradicional().getChanga().getTitulo(),
                    c.getPostulacion().getChangaTradicional().getChanga().getDescripcion()
            );
        }).collect(Collectors.toList());
    }

        // Construir resumen de chat de postulación
    public ChatPostulacionResumenDTO construirResumen(Long idChatPostulacion, Long idRemitente) {
        ChatPostulacion chat = chatPostulacionRepositorio.findById(idChatPostulacion)
                .orElseThrow(() -> new RuntimeException("Chat de postulación no encontrado"));

        Usuario cliente = chat.getPostulacion().getChangaTradicional().getChanga().getUsuario();
        Usuario changuero = chat.getPostulacion().getUsuario();

        //Determinar receptor
        Usuario receptor = idRemitente.equals(cliente.getIdUsuario()) ? changuero : cliente;

        Mensaje ultimoMensaje = mensajeRepositorio
                .findByChatPostulacion_IdChatPostulacionOrderByFechaEnvioAsc(idChatPostulacion)
                .stream()
                .reduce((first, second) -> second)
                .orElse(null);

        return new ChatPostulacionResumenDTO(
                chat.getIdChatPostulacion(),
                receptor.getNombreUsuario(),
                receptor.getImagenPerfil() != null ? receptor.getImagenPerfil().getUrl() : null,
                ultimoMensaje != null ? ultimoMensaje.getContenido() : "",
                ultimoMensaje != null ? ultimoMensaje.getFechaEnvio() : null,
                chat.getPostulacion().getChangaTradicional().getIdChangaTradicional(),
                chat.getPostulacion().getChangaTradicional().getChanga().getTitulo(),
                chat.getPostulacion().getChangaTradicional().getChanga().getDescripcion()
        );
    }

    public ChatPostulacion obtenerChatPostulacion(Long idChatPostulacion) {
        return chatPostulacionRepositorio.findById(idChatPostulacion)
                .orElseThrow(() -> new RuntimeException("Chat de postulación no encontrado"));
    }

    @Transactional
    public List<Long> marcarMensajesComoLeidos(Long idChatPostulacion, Long idUsuario) {
        ChatPostulacion chat = chatPostulacionRepositorio.findById(idChatPostulacion)
                .orElseThrow(() -> new RuntimeException("Chat de postulación no encontrado"));

        List<Mensaje> noLeidos = chat.getMensajes().stream()
                .filter(m -> !m.getRemitente().getIdUsuario().equals(idUsuario) && !m.getLeido())
                .collect(Collectors.toList());

        if (noLeidos.isEmpty()) {
            return List.of();
        }

        noLeidos.forEach(m -> {
            m.setLeido(true);
            m.setEstadoEntrega("LEIDO");
        });
        mensajeRepositorio.saveAll(noLeidos);

        return noLeidos.stream().map(Mensaje::getIdMensaje).collect(Collectors.toList());
    }

}

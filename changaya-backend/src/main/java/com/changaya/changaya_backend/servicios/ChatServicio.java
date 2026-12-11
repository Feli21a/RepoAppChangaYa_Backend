package com.changaya.changaya_backend.servicios;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ChatResumenDTO;
import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.enums.EstadoChanga;
import com.changaya.changaya_backend.enums.TipoMensaje;
import com.changaya.changaya_backend.eventos.MensajeEnviadoEvent;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.Mensaje;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChatRepositorio;
import com.changaya.changaya_backend.repositorios.MensajeRepositorio;
import com.changaya.changaya_backend.repositorios.UsuarioRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ChatServicio {

    private final ChatRepositorio chatRepositorio;
    private final MensajeRepositorio mensajeRepositorio;
    private final UsuarioRepositorio usuarioRepositorio;
    private final SimpMessagingTemplate messagingTemplate;

    // Eventos del ciclo de vida (paquete eventos/).
    @Autowired
    private ApplicationEventPublisher eventos;

    // RF21 (módulo de Juan). Null en los tests que arman el servicio a mano.
    @Autowired
    private BloqueoServicio bloqueoServicio;

    public ChatServicio(ChatRepositorio chatRepositorio,
            MensajeRepositorio mensajeRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            SimpMessagingTemplate messagingTemplate) {
        this.chatRepositorio = chatRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.messagingTemplate = messagingTemplate;
    }

    /**
     * RF21: entre bloqueados no se mandan mensajes, salvo mientras la changa
     * del chat sigue en marcha: bloquear no la cancela, y la tienen que poder
     * coordinar hasta terminarla.
     */
    private void verificarPuedeEscribir(Chat chat) {
        if (bloqueoServicio == null || changaEnMarcha(chat.getChanga())) {
            return;
        }
        bloqueoServicio.verificarNoBloqueados(
                chat.getCliente().getIdUsuario(), chat.getChanguero().getIdUsuario());
    }

    static boolean changaEnMarcha(Changa changa) {
        if (changa == null) {
            return false;
        }
        EstadoChanga estado = changa.getEstado();
        return estado == EstadoChanga.PENDIENTE
                || estado == EstadoChanga.EN_CURSO
                || estado == EstadoChanga.PENDIENTE_CONFIRMACION;
    }

    private void publicarMensajeEnviado(Chat chat, Usuario remitente) {
        Usuario receptor = remitente.getIdUsuario().equals(chat.getCliente().getIdUsuario())
                ? chat.getChanguero()
                : chat.getCliente();
        eventos.publishEvent(new MensajeEnviadoEvent(
                chat.getIdChat(), remitente.getIdUsuario(), receptor.getIdUsuario(),
                MensajeEnviadoEvent.CHAT_CHANGA));
    }

    //Crear chat si no existe (al asignar changuero)
    @Transactional
    public Chat crearChatSiNoExiste(Changa changa) {
        if (changa.getChangueroAsignado() == null) {
            return null;
        }

        Usuario cliente = changa.getUsuario();
        Usuario changuero = changa.getChangueroAsignado();

        Chat chatExistente = chatRepositorio
                .findByClienteAndChanguero(cliente, changuero)
                .orElse(null);

        if (chatExistente != null) {
            chatExistente.setChanga(changa);
            chatExistente.setActivo(true);
            chatRepositorio.save(chatExistente);
            return chatExistente;
        }

        Chat nuevo = new Chat(changa, cliente, changuero);
        nuevo.setActivo(true);
        return chatRepositorio.save(nuevo);
    }

    @Transactional
    public MensajeDTO enviarMensaje(Long idChat, Usuario remitente, EnviarMensajeRequest request) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        if (!chat.isActivo()) {
            throw new RuntimeException("El chat está cerrado. No se pueden enviar más mensajes.");
        }

        if (!remitente.equals(chat.getCliente()) && !remitente.equals(chat.getChanguero())) {
            throw new RuntimeException("Usuario no autorizado en este chat");
        }
        verificarPuedeEscribir(chat);

        Mensaje mensaje = new Mensaje(chat, remitente, request.getContenido(), "ENTREGADO");
        mensaje.setTipoMensaje(TipoMensaje.MENSAJE);

        Mensaje guardado = mensajeRepositorio.save(mensaje);
        publicarMensajeEnviado(chat, remitente);

        String tipoChat = (guardado.getChat() != null) ? "CHANGA" : "POSTULACION";

        return new MensajeDTO(
                guardado.getIdMensaje(),
                guardado.getRemitente().getIdUsuario(),
                guardado.getContenido(),
                guardado.getFechaEnvio(),
                guardado.getLeido(),
                tipoChat,
                guardado.getEstadoEntrega(),
                guardado.getTipoMensaje().name()
        );
    }

        //webSocket
    @Transactional
    public MensajeDTO enviarMensajeWebSocket(Long idChat, Long idRemitente, String contenido) {
        Usuario remitente = usuarioRepositorio.findById(idRemitente)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        if (!chat.isActivo()) {
            throw new RuntimeException("El chat está cerrado. No se pueden enviar más mensajes.");
        }

        if (!remitente.equals(chat.getCliente()) && !remitente.equals(chat.getChanguero())) {
            throw new RuntimeException("Usuario no autorizado en este chat");
        }
        verificarPuedeEscribir(chat);

        Mensaje mensaje = new Mensaje(chat, remitente, contenido, "ENTREGADO");
        mensaje.setTipoMensaje(TipoMensaje.MENSAJE);

        Mensaje guardado = mensajeRepositorio.save(mensaje);
        publicarMensajeEnviado(chat, remitente);

        //Constru manualmente el DTO (más control y compatibilidad con frontend)
        MensajeDTO dto = new MensajeDTO(
                guardado.getIdMensaje(),
                guardado.getRemitente().getIdUsuario(),
                guardado.getContenido(),
                guardado.getFechaEnvio(),
                guardado.getLeido(),
                "CHANGA",
                guardado.getEstadoEntrega(),
                guardado.getTipoMensaje().name()
        );

        
        messagingTemplate.convertAndSend("/topic/chat/" + idChat, dto);

        //Actualizar los listados de chats de ambos usuarios
        ChatResumenDTO resumenCliente = construirResumenChat(chat, chat.getCliente().getIdUsuario());
        ChatResumenDTO resumenChanguero = construirResumenChat(chat, chat.getChanguero().getIdUsuario());

        messagingTemplate.convertAndSend("/topic/chats/" + chat.getCliente().getIdUsuario(), resumenCliente);
        messagingTemplate.convertAndSend("/topic/chats/" + chat.getChanguero().getIdUsuario(), resumenChanguero);

        return dto;
    }

    
        //MARCAR MENSAJES COMO LEÍDOS
     
    @Transactional
    public List<Long> marcarMensajesComoLeidos(Long idChat, Long idUsuario) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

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

        // Notificar actualización de estado
        noLeidos.forEach(m -> {
            MensajeDTO dto = new MensajeDTO(
                    m.getIdMensaje(),
                    m.getRemitente().getIdUsuario(),
                    m.getContenido(),
                    m.getFechaEnvio(),
                    true,
                    "CHANGA",
                    "LEIDO",
                    m.getTipoMensaje() != null ? m.getTipoMensaje().name() : TipoMensaje.MENSAJE.name()
            );
            messagingTemplate.convertAndSend("/topic/chat/" + idChat, dto);
        });

        return noLeidos.stream().map(Mensaje::getIdMensaje).collect(Collectors.toList());
    }

    
    public List<MensajeDTO> obtenerMensajes(Long idChat) {
        return mensajeRepositorio.findByChat_IdChatOrderByFechaEnvioAsc(idChat)
                .stream()
                .map(m -> new MensajeDTO(
                m.getIdMensaje(),
                m.getRemitente().getIdUsuario(),
                m.getContenido(),
                m.getFechaEnvio(),
                m.getLeido(),
                m.getChat() != null ? "CHANGA" : "POSTULACION",
                m.getEstadoEntrega(),
                m.getTipoMensaje() != null ? m.getTipoMensaje().name() : TipoMensaje.MENSAJE.name()
        ))
                .collect(Collectors.toList());
    }

    
    public List<ChatResumenDTO> listarChatsPorUsuario(Long idUsuario) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Chat> chats = chatRepositorio.findByClienteOrChanguero(usuario, usuario);

        return chats.stream().map(chat -> {
            Usuario receptor = chat.getCliente().getIdUsuario().equals(idUsuario)
                    ? chat.getChanguero()
                    : chat.getCliente();

            String fotoReceptor = (receptor != null && receptor.getImagenPerfil() != null)
                    ? receptor.getImagenPerfil().getUrl()
                    : null;

            Mensaje ultimo = (chat.getMensajes() != null && !chat.getMensajes().isEmpty())
                    ? chat.getMensajes().stream()
                            .max(Comparator.comparing(Mensaje::getFechaEnvio))
                            .orElse(null)
                    : null;

            Changa changa = chat.getChanga();

            return new ChatResumenDTO(
                    chat.getIdChat(),
                    receptor != null ? receptor.getNombreUsuario() : "Usuario desconocido",
                    fotoReceptor,
                    ultimo != null ? ultimo.getContenido() : null,
                    ultimo != null ? ultimo.getFechaEnvio() : null,
                    changa != null ? changa.getIdChanga() : null,
                    changa != null ? changa.getTitulo() : null,
                    changa != null ? changa.getDescripcion() : null,
                    changa != null ? changa.getTipoChanga().toString() : null
            );
        }).collect(Collectors.toList());
    }

    
    public Chat obtenerChat(Long idChat) {
        return chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));
    }

    public ChatResumenDTO obtenerChatPorChanga(Long idChanga) {
        Chat chat = chatRepositorio.findByChanga_IdChanga(idChanga)
                .orElseThrow(() -> new RuntimeException("No se encontró chat para esta changa"));

        Usuario cliente = chat.getCliente();
        Usuario changuero = chat.getChanguero();

        Usuario receptor = cliente != null ? changuero : null;
        String fotoReceptor = (receptor != null && receptor.getImagenPerfil() != null)
                ? receptor.getImagenPerfil().getUrl()
                : null;

        Mensaje ultimo = (chat.getMensajes() != null && !chat.getMensajes().isEmpty())
                ? chat.getMensajes().stream()
                        .max(Comparator.comparing(Mensaje::getFechaEnvio))
                        .orElse(null)
                : null;

        Changa changa = chat.getChanga();

        return new ChatResumenDTO(
                chat.getIdChat(),
                receptor != null ? receptor.getNombreUsuario() : "Usuario desconocido",
                fotoReceptor,
                ultimo != null ? ultimo.getContenido() : null,
                ultimo != null ? ultimo.getFechaEnvio() : null,
                changa != null ? changa.getIdChanga() : null,
                changa != null ? changa.getTitulo() : null,
                changa != null ? changa.getDescripcion() : null,
                changa != null ? changa.getTipoChanga().toString() : null
        );
    }

    
    private ChatResumenDTO construirResumenChat(Chat chat, Long idUsuario) {
        Usuario receptor = chat.getCliente().getIdUsuario().equals(idUsuario)
                ? chat.getChanguero()
                : chat.getCliente();

        String fotoReceptor = (receptor != null && receptor.getImagenPerfil() != null)
                ? receptor.getImagenPerfil().getUrl()
                : null;

        Mensaje ultimo = chat.getMensajes().stream()
                .max(Comparator.comparing(Mensaje::getFechaEnvio))
                .orElse(null);

        Changa changa = chat.getChanga();

        return new ChatResumenDTO(
                chat.getIdChat(),
                receptor != null ? receptor.getNombreUsuario() : "Usuario desconocido",
                fotoReceptor,
                ultimo != null ? ultimo.getContenido() : null,
                ultimo != null ? ultimo.getFechaEnvio() : null,
                changa != null ? changa.getIdChanga() : null,
                changa != null ? changa.getTitulo() : null,
                changa != null ? changa.getDescripcion() : null,
                changa != null ? changa.getTipoChanga().toString() : null
        );
    }

    
     
    @Transactional
    public void eliminarChat(Long idChat) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        if (chat.getMensajes() != null && !chat.getMensajes().isEmpty()) {
            mensajeRepositorio.deleteAll(chat.getMensajes());
        }

        chatRepositorio.delete(chat);
    }
    

    @Transactional
    public void deshabilitarChatPorChanga(Long idChanga) {
        chatRepositorio.findByChanga_IdChanga(idChanga).ifPresent(chat -> {
            chat.setActivo(false);
            chatRepositorio.save(chat);
        });
    }
}

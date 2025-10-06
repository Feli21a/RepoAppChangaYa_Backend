package com.changaya.changaya_backend.servicios;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.ChatResumenDTO;
import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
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

    public ChatServicio(ChatRepositorio chatRepositorio,
            MensajeRepositorio mensajeRepositorio,
            UsuarioRepositorio usuarioRepositorio,
            SimpMessagingTemplate messagingTemplate) {
        this.chatRepositorio = chatRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
        this.usuarioRepositorio = usuarioRepositorio;
        this.messagingTemplate = messagingTemplate;
    }

    @Transactional
    public Chat crearChatSiNoExiste(Changa changa) {
        if (changa.getChangueroAsignado() == null) {
            return null;
        }

        Usuario cliente = changa.getUsuario();
        Usuario changuero = changa.getChangueroAsignado();

        // 🔍 Buscar si ya existe un chat entre este cliente y changuero
        Chat chatExistente = chatRepositorio
                .findByClienteAndChanguero(cliente, changuero)
                .orElse(null);

        if (chatExistente != null) {
            // ✅ Si ya existe, actualizar la asociación a la nueva changa
            chatExistente.setChanga(changa);
            chatExistente.setActivo(true);
            chatRepositorio.save(chatExistente);
            return chatExistente;
        }

        // 🚀 Si no existe, crear uno nuevo
        Chat nuevo = new Chat(changa, cliente, changuero);
        nuevo.setActivo(true);
        return chatRepositorio.save(nuevo);
    }

    @Transactional
    public MensajeDTO enviarMensaje(Long idChat, Usuario remitente, EnviarMensajeRequest request) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        // 🚫 Verificar si el chat está deshabilitado
        if (!chat.isActivo()) {
            throw new RuntimeException("El chat está cerrado. No se pueden enviar más mensajes.");
        }

        if (!remitente.equals(chat.getCliente()) && !remitente.equals(chat.getChanguero())) {
            throw new RuntimeException("Usuario no autorizado en este chat");
        }

        Mensaje mensaje = new Mensaje(chat, remitente, request.getContenido());
        Mensaje guardado = mensajeRepositorio.save(mensaje);

        String tipo = (guardado.getChat() != null) ? "CHANGA" : "POSTULACION";

        return new MensajeDTO(
                guardado.getIdMensaje(),
                guardado.getRemitente().getIdUsuario(),
                guardado.getContenido(),
                guardado.getFechaEnvio(),
                guardado.getLeido(),
                tipo
        );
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
                m.getChat() != null ? "CHANGA" : "POSTULACION"
        ))
                .collect(Collectors.toList());
    }

    // 🔹 Listar chats de un usuario
    public List<ChatResumenDTO> listarChatsPorUsuario(Long idUsuario) {
        Usuario usuario = usuarioRepositorio.findById(idUsuario)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        List<Chat> chats = chatRepositorio.findByClienteOrChanguero(usuario, usuario);

        return chats.stream().map(chat -> {
            // Determinar receptor
            Usuario receptor = chat.getCliente().getIdUsuario().equals(idUsuario)
                    ? chat.getChanguero()
                    : chat.getCliente();

            String fotoReceptor = (receptor != null && receptor.getImagenPerfil() != null)
                    ? receptor.getImagenPerfil().getUrl()
                    : null;

            // Último mensaje
            Mensaje ultimo = (chat.getMensajes() != null && !chat.getMensajes().isEmpty())
                    ? chat.getMensajes().stream()
                            .max(Comparator.comparing(Mensaje::getFechaEnvio))
                            .orElse(null)
                    : null;

            // 🔹 Datos de la changa asociada
            Changa changa = chat.getChanga();
            Long idChanga = changa != null ? changa.getIdChanga() : null;
            String tituloChanga = changa != null ? changa.getTitulo() : null;
            String descripcionChanga = changa != null ? changa.getDescripcion() : null;
            String tipoChanga = changa != null ? changa.getTipoChanga().toString() : null;

            return new ChatResumenDTO(
                    chat.getIdChat(),
                    receptor != null ? receptor.getNombreUsuario() : "Usuario desconocido",
                    fotoReceptor,
                    ultimo != null ? ultimo.getContenido() : null,
                    ultimo != null ? ultimo.getFechaEnvio() : null,
                    idChanga,
                    tituloChanga,
                    descripcionChanga,
                    tipoChanga
            );
        }).collect(Collectors.toList());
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

        // 🔹 Datos de la changa asociada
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
    public MensajeDTO enviarMensajeWebSocket(Long idChat, Long idRemitente, String contenido) {
        Usuario remitente = usuarioRepositorio.findById(idRemitente)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));

        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        // 🚫 Verificar si el chat está deshabilitado
        if (!chat.isActivo()) {
            throw new RuntimeException("El chat está cerrado. No se pueden enviar más mensajes.");
        }

        // ✅ Validar acceso
        if (!remitente.equals(chat.getCliente()) && !remitente.equals(chat.getChanguero())) {
            throw new RuntimeException("Usuario no autorizado en este chat");
        }

        // 💾 Guardar mensaje
        Mensaje mensaje = new Mensaje(chat, remitente, contenido);
        Mensaje guardado = mensajeRepositorio.save(mensaje);

        // 📦 Crear DTO para enviar al chat abierto
        MensajeDTO dto = new MensajeDTO(
                guardado.getIdMensaje(),
                guardado.getRemitente().getIdUsuario(),
                guardado.getContenido(),
                guardado.getFechaEnvio(),
                guardado.getLeido(),
                "CHANGA"
        );

        // 🔄 Actualizar listado de chats en tiempo real
        ChatResumenDTO resumenCliente = construirResumenChat(chat, chat.getCliente().getIdUsuario());
        ChatResumenDTO resumenChanguero = construirResumenChat(chat, chat.getChanguero().getIdUsuario());

        messagingTemplate.convertAndSend("/topic/chats/" + chat.getCliente().getIdUsuario(), resumenCliente);
        messagingTemplate.convertAndSend("/topic/chats/" + chat.getChanguero().getIdUsuario(), resumenChanguero);

        return dto;
    }

    @Transactional
    public void eliminarChat(Long idChat) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        // Primero eliminamos los mensajes asociados (para no violar FK)
        if (chat.getMensajes() != null && !chat.getMensajes().isEmpty()) {
            mensajeRepositorio.deleteAll(chat.getMensajes());
        }

        // Luego eliminamos el chat
        chatRepositorio.delete(chat);
    }

    @Transactional
    public void deshabilitarChatPorChanga(Long idChanga) {
        chatRepositorio.findByChanga_IdChanga(idChanga).ifPresent(chat -> {
            chat.setActivo(false);
            chatRepositorio.save(chat);
        });
    }

    @Transactional
    public void marcarMensajesComoLeidos(Long idChat, Long idUsuario) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

        System.out.println("🟢 Chat encontrado: " + chat.getIdChat());
        System.out.println("🟢 Total mensajes: " + chat.getMensajes().size());

        List<Mensaje> noLeidos = chat.getMensajes().stream()
                .filter(m -> !m.getRemitente().getIdUsuario().equals(idUsuario) && !m.getLeido())
                .collect(Collectors.toList());

        System.out.println("🟠 Mensajes no leídos encontrados: " + noLeidos.size());

        if (!noLeidos.isEmpty()) {
            noLeidos.forEach(m -> m.setLeido(true));
            mensajeRepositorio.saveAll(noLeidos);
            System.out.println("✅ Mensajes marcados como leídos");
        } else {
            System.out.println("ℹ️ No hay mensajes por marcar como leídos");
        }
    }

}

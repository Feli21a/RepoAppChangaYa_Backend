package com.changaya.changaya_backend.servicios;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

import com.changaya.changaya_backend.DTOs.EnviarMensajeRequest;
import com.changaya.changaya_backend.DTOs.MensajeDTO;
import com.changaya.changaya_backend.modelos.Changa;
import com.changaya.changaya_backend.modelos.Chat;
import com.changaya.changaya_backend.modelos.Mensaje;
import com.changaya.changaya_backend.modelos.Usuario;
import com.changaya.changaya_backend.repositorios.ChatRepositorio;
import com.changaya.changaya_backend.repositorios.MensajeRepositorio;

import jakarta.transaction.Transactional;

@Service
public class ChatServicio {

    private final ChatRepositorio chatRepositorio;
    private final MensajeRepositorio mensajeRepositorio;

    public ChatServicio(ChatRepositorio chatRepositorio, MensajeRepositorio mensajeRepositorio) {
        this.chatRepositorio = chatRepositorio;
        this.mensajeRepositorio = mensajeRepositorio;
    }

    @Transactional
    public Chat crearChatSiNoExiste(Changa changa) {
        // 🚨 si la changa todavía no tiene changuero, no se crea chat
        if (changa.getChangueroAsignado() == null) {
            return null;
        }

        return chatRepositorio.findByChanga(changa)
                .orElseGet(() -> {
                    Chat nuevo = new Chat(changa, changa.getUsuario(), changa.getChangueroAsignado());
                    nuevo.setActivo(true);
                    return chatRepositorio.save(nuevo);
                });
    }

    @Transactional
    public MensajeDTO enviarMensaje(Long idChat, Usuario remitente, EnviarMensajeRequest request) {
        Chat chat = chatRepositorio.findById(idChat)
                .orElseThrow(() -> new RuntimeException("Chat no encontrado"));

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

}

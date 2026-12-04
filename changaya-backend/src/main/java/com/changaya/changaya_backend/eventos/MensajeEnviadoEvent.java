package com.changaya.changaya_backend.eventos;

/**
 * Se envió un mensaje de chat.
 *
 * tipoChat es "CHANGA" (idChat es de la tabla chat) o "POSTULACION" (idChat es
 * de chat_postulacion), porque los ids de los dos chats se pueden repetir.
 */
public record MensajeEnviadoEvent(Long idChat, Long idEmisor, Long idReceptor, String tipoChat) {

    public static final String CHAT_CHANGA = "CHANGA";
    public static final String CHAT_POSTULACION = "POSTULACION";
}

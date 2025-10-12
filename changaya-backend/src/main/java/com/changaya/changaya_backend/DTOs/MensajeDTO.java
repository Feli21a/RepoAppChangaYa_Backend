package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

import com.changaya.changaya_backend.enums.TipoMensaje;
import com.changaya.changaya_backend.modelos.Mensaje;

/**
 * DTO para enviar mensajes del chat hacia el frontend (Flutter) Incluye
 * información esencial como tipo de mensaje, estado y contenido.
 */
public class MensajeDTO {

    private Long idMensaje;
    private Long idRemitente;
    private String contenido;
    private LocalDateTime fechaEnvio;
    private Boolean leido;
    private String tipoChat; // "CHANGA" o "POSTULACION"
    private String estadoEntrega;
    private String tipoMensaje; // 👈 NUEVO: tipo de mensaje (MENSAJE, CONFIRMACION_CHANGA, etc.)

    // =============================================================
    // 🧱 Constructores
    // =============================================================
    public MensajeDTO(Long idMensaje,
            Long idRemitente,
            String contenido,
            LocalDateTime fechaEnvio,
            Boolean leido,
            String tipoChat,
            String estadoEntrega,
            String tipoMensaje) {
        this.idMensaje = idMensaje;
        this.idRemitente = idRemitente;
        this.contenido = contenido;
        this.fechaEnvio = fechaEnvio;
        this.leido = leido;
        this.tipoChat = tipoChat;
        this.estadoEntrega = estadoEntrega;
        this.tipoMensaje = tipoMensaje;
    }

    /**
     * Constructor directo desde entidad Mensaje
     */
    public MensajeDTO(Mensaje mensaje) {
        this.idMensaje = mensaje.getIdMensaje();
        this.idRemitente = mensaje.getRemitente() != null ? mensaje.getRemitente().getIdUsuario() : null;
        this.contenido = mensaje.getContenido();
        this.fechaEnvio = mensaje.getFechaEnvio();
        this.leido = mensaje.getLeido();
        this.tipoChat = (mensaje.getChat() != null) ? "CHANGA" : "POSTULACION";
        this.estadoEntrega = mensaje.getEstadoEntrega();
        this.tipoMensaje = (mensaje.getTipoMensaje() != null)
                ? mensaje.getTipoMensaje().name()
                : TipoMensaje.MENSAJE.name();
    }

    // =============================================================
    // 🔹 Getters y Setters
    // =============================================================
    public Long getIdMensaje() {
        return idMensaje;
    }

    public void setIdMensaje(Long idMensaje) {
        this.idMensaje = idMensaje;
    }

    public Long getIdRemitente() {
        return idRemitente;
    }

    public void setIdRemitente(Long idRemitente) {
        this.idRemitente = idRemitente;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public Boolean getLeido() {
        return leido;
    }

    public void setLeido(Boolean leido) {
        this.leido = leido;
    }

    public String getTipoChat() {
        return tipoChat;
    }

    public void setTipoChat(String tipoChat) {
        this.tipoChat = tipoChat;
    }

    public String getEstadoEntrega() {
        return estadoEntrega;
    }

    public void setEstadoEntrega(String estadoEntrega) {
        this.estadoEntrega = estadoEntrega;
    }

    public String getTipoMensaje() {
        return tipoMensaje;
    }

    public void setTipoMensaje(String tipoMensaje) {
        this.tipoMensaje = tipoMensaje;
    }
}

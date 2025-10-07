package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

public class MensajeDTO {

    private Long idMensaje;
    private Long idRemitente;
    private String contenido;
    private LocalDateTime fechaEnvio;
    private Boolean leido;
    private String tipoChat; // "CHANGA" o "POSTULACION"
    private String estadoEntrega; // 👈 nuevo

    public MensajeDTO(Long idMensaje, Long idRemitente, String contenido, LocalDateTime fechaEnvio, Boolean leido, String tipoChat, String estadoEntrega) {
        this.idMensaje = idMensaje;
        this.idRemitente = idRemitente;
        this.contenido = contenido;
        this.fechaEnvio = fechaEnvio;
        this.leido = leido;
        this.tipoChat = tipoChat;
        this.estadoEntrega = estadoEntrega;
    }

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

    public String getEstadoEntrega() {
        return estadoEntrega;
    }

    public void setEstadoEntrega(String estadoEntrega) {
        this.estadoEntrega = estadoEntrega;
    }

    public String getTipoChat() {
        return tipoChat;
    }

    public void setTipoChat(String tipoChat) {
        this.tipoChat = tipoChat;
    }
}

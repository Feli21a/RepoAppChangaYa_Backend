package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

/**
 * DTO para representar los chats de postulaciones (temporales). Incluye
 * información del receptor, la changa asociada y el último mensaje.
 */
public class ChatPostulacionResumenDTO {

    private Long idChatPostulacion;
    private String nombreReceptor;
    private String fotoReceptor;
    private String ultimoMensaje;
    private LocalDateTime fechaUltimoMensaje;

    private Long idChangaTradicional;
    private String tituloChanga;
    private String descripcionChanga;

    public ChatPostulacionResumenDTO(Long idChatPostulacion,
            String nombreReceptor,
            String fotoReceptor,
            String ultimoMensaje,
            LocalDateTime fechaUltimoMensaje,
            Long idChangaTradicional,
            String tituloChanga,
            String descripcionChanga) {
        this.idChatPostulacion = idChatPostulacion;
        this.nombreReceptor = nombreReceptor;
        this.fotoReceptor = fotoReceptor;
        this.ultimoMensaje = ultimoMensaje;
        this.fechaUltimoMensaje = fechaUltimoMensaje;
        this.idChangaTradicional = idChangaTradicional;
        this.tituloChanga = tituloChanga;
        this.descripcionChanga = descripcionChanga;
    }

    // === Getters & Setters ===
    public Long getIdChatPostulacion() {
        return idChatPostulacion;
    }

    public void setIdChatPostulacion(Long idChatPostulacion) {
        this.idChatPostulacion = idChatPostulacion;
    }

    public String getNombreReceptor() {
        return nombreReceptor;
    }

    public void setNombreReceptor(String nombreReceptor) {
        this.nombreReceptor = nombreReceptor;
    }

    public String getFotoReceptor() {
        return fotoReceptor;
    }

    public void setFotoReceptor(String fotoReceptor) {
        this.fotoReceptor = fotoReceptor;
    }

    public String getUltimoMensaje() {
        return ultimoMensaje;
    }

    public void setUltimoMensaje(String ultimoMensaje) {
        this.ultimoMensaje = ultimoMensaje;
    }

    public LocalDateTime getFechaUltimoMensaje() {
        return fechaUltimoMensaje;
    }

    public void setFechaUltimoMensaje(LocalDateTime fechaUltimoMensaje) {
        this.fechaUltimoMensaje = fechaUltimoMensaje;
    }

    public Long getIdChangaTradicional() {
        return idChangaTradicional;
    }

    public void setIdChangaTradicional(Long idChangaTradicional) {
        this.idChangaTradicional = idChangaTradicional;
    }

    public String getTituloChanga() {
        return tituloChanga;
    }

    public void setTituloChanga(String tituloChanga) {
        this.tituloChanga = tituloChanga;
    }

    public String getDescripcionChanga() {
        return descripcionChanga;
    }

    public void setDescripcionChanga(String descripcionChanga) {
        this.descripcionChanga = descripcionChanga;
    }
}

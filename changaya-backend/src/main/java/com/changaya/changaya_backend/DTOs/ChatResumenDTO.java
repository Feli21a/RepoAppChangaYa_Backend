package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

public class ChatResumenDTO {

    private Long idChat;
    private String nombreReceptor;
    private String fotoReceptor;
    private String ultimoMensaje;
    private LocalDateTime fechaUltimoMensaje;

    // === Constructor vacío (necesario para serialización) ===
    public ChatResumenDTO() {
    }

    // === Constructor completo ===
    public ChatResumenDTO(Long idChat, String nombreReceptor, String fotoReceptor,
            String ultimoMensaje, LocalDateTime fechaUltimoMensaje) {
        this.idChat = idChat;
        this.nombreReceptor = nombreReceptor;
        this.fotoReceptor = fotoReceptor;
        this.ultimoMensaje = ultimoMensaje;
        this.fechaUltimoMensaje = fechaUltimoMensaje;
    }

    // === Getters y Setters ===
    public Long getIdChat() {
        return idChat;
    }

    public void setIdChat(Long idChat) {
        this.idChat = idChat;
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
}

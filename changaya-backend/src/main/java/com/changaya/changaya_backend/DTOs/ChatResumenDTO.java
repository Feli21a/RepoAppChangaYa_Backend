package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

public class ChatResumenDTO {

    private Long idChat;
    private String nombreReceptor;
    private String fotoReceptor;
    private String ultimoMensaje;
    private LocalDateTime fechaUltimoMensaje;

    // 🔹 Nuevos campos de referencia a la changa
    private Long idChanga;
    private String tituloChanga;
    private String descripcionChanga;
    private String tipoChanga;

    // ✅ Constructor extendido
    public ChatResumenDTO(Long idChat, String nombreReceptor, String fotoReceptor,
            String ultimoMensaje, LocalDateTime fechaUltimoMensaje,
            Long idChanga, String tituloChanga,
            String descripcionChanga, String tipoChanga) {
        this.idChat = idChat;
        this.nombreReceptor = nombreReceptor;
        this.fotoReceptor = fotoReceptor;
        this.ultimoMensaje = ultimoMensaje;
        this.fechaUltimoMensaje = fechaUltimoMensaje;
        this.idChanga = idChanga;
        this.tituloChanga = tituloChanga;
        this.descripcionChanga = descripcionChanga;
        this.tipoChanga = tipoChanga;
    }

    // ✅ Constructor básico (sin changa)
    public ChatResumenDTO(Long idChat, String nombreReceptor, String fotoReceptor,
            String ultimoMensaje, LocalDateTime fechaUltimoMensaje) {
        this(idChat, nombreReceptor, fotoReceptor, ultimoMensaje, fechaUltimoMensaje, null, null, null, null);
    }

    // Getters y Setters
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

    public Long getIdChanga() {
        return idChanga;
    }

    public void setIdChanga(Long idChanga) {
        this.idChanga = idChanga;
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

    public String getTipoChanga() {
        return tipoChanga;
    }

    public void setTipoChanga(String tipoChanga) {
        this.tipoChanga = tipoChanga;
    }
}

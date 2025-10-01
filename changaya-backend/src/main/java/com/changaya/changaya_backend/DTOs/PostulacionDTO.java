package com.changaya.changaya_backend.DTOs;

public class PostulacionDTO {

    private Long idPostulacion;
    private Long idUsuarioChanguero;
    private String nombreUsuario;
    private String fotoPerfilUrl;
    private Double valoracionPromedio; // promedio de valoraciones que recibió el changuero
    private String estado;
    private Long idChat; // 👈 nuevo

    // === Constructor ===
    public PostulacionDTO(Long idPostulacion, Long idUsuarioChanguero, String nombreUsuario, String fotoPerfilUrl, Double valoracionPromedio, String estado, Long idChat) { // 👈 nuevo
        this.idPostulacion = idPostulacion;
        this.idUsuarioChanguero = idUsuarioChanguero;
        this.nombreUsuario = nombreUsuario;
        this.fotoPerfilUrl = fotoPerfilUrl;
        this.valoracionPromedio = valoracionPromedio;
        this.estado = estado;
        this.idChat = idChat; // 👈 nuevo
    }

    // === Getters y Setters ===
    public Long getIdPostulacion() {
        return idPostulacion;
    }

    public void setIdPostulacion(Long idPostulacion) {
        this.idPostulacion = idPostulacion;
    }

    public Long getIdUsuarioChanguero() {
        return idUsuarioChanguero;
    }

    public void setIdUsuarioChanguero(Long idUsuarioChanguero) {
        this.idUsuarioChanguero = idUsuarioChanguero;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getFotoPerfilUrl() {
        return fotoPerfilUrl;
    }

    public void setFotoPerfilUrl(String fotoPerfilUrl) {
        this.fotoPerfilUrl = fotoPerfilUrl;
    }

    public Double getValoracionPromedio() {
        return valoracionPromedio;
    }

    public void setValoracionPromedio(Double valoracionPromedio) {
        this.valoracionPromedio = valoracionPromedio;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdChat() {
        return idChat;
    }

    public void setIdChat(Long idChat) {
        this.idChat = idChat;
    }
}

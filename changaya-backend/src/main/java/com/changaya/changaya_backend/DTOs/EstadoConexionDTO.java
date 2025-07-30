package com.changaya.changaya_backend.DTOs;

public class EstadoConexionDTO {

    private Long idUsuario;
    private Boolean estadoConexion;

    // === Constructores ===
    public EstadoConexionDTO() {}

    public EstadoConexionDTO(Long idUsuario, Boolean estadoConexion) {
        this.idUsuario = idUsuario;
        this.estadoConexion = estadoConexion;
    }

    // === Getters y Setters ===
    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Boolean getEstadoConexion() {
        return estadoConexion;
    }

    public void setEstadoConexion(Boolean estadoConexion) {
        this.estadoConexion = estadoConexion;
    }
}

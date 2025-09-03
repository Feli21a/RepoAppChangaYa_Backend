package com.changaya.changaya_backend.DTOs;

public class UsuarioListaDTO {

    private Long idUsuario;
    private String nombreCompleto;
    private String nombreUsuario;

    public UsuarioListaDTO(Long idUsuario, String nombreCompleto, String nombreUsuario) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }
}

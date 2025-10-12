package com.changaya.changaya_backend.DTOs;

public class UsuarioListaDTO {

    private Long idUsuario;
    private String nombreCompleto;
    private String nombreUsuario;
    private String tipoCuenta;
    private String urlFotoPerfil;

    public UsuarioListaDTO(Long idUsuario, String nombreCompleto, String nombreUsuario, String tipoCuenta, String urlFotoPerfil) {
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.tipoCuenta = tipoCuenta;
        this.urlFotoPerfil = urlFotoPerfil;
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

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public String getUrlFotoPerfil() {
        return urlFotoPerfil;
    }

}

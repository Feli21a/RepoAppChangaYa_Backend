package com.changaya.changaya_backend.DTOs;

public class LoginResponseDTO {

    private String token;
    private UsuarioPerfilDTO usuario;

    public LoginResponseDTO(String token, UsuarioPerfilDTO usuario) {
        this.token = token;
        this.usuario = usuario;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public UsuarioPerfilDTO getUsuario() {
        return usuario;
    }

    public void setUsuario(UsuarioPerfilDTO usuario) {
        this.usuario = usuario;
    }
}

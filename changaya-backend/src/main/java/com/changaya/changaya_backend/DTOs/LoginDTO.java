package com.changaya.changaya_backend.DTOs;

public class LoginDTO {

    private String identificador; // puede ser email o nombre de usuario
    private String contrasena;

    public LoginDTO() {}

    public LoginDTO(String identificador, String contrasena) {
        this.identificador = identificador;
        this.contrasena = contrasena;
    }

    public String getIdentificador() {
        return identificador;
    }

    public void setIdentificador(String identificador) {
        this.identificador = identificador;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}


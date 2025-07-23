package com.changaya.changaya_backend.DTOs;

public class LoginDTO {

    private String email; // puede ser email o nombre de usuario
    private String contrasena;

    public LoginDTO() {}

    public LoginDTO(String email, String contrasena) {
        this.email = email;
        this.contrasena = contrasena;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }
}


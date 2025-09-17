package com.changaya.changaya_backend.DTOs;

public class CambioContraseniaDTO {
    private String contrasenaActual;
    private String nuevaContrasenia;

    public String getContrasenaActual() {
        return contrasenaActual;
    }
    public void setContrasenaActual(String contrasenaActual) {
        this.contrasenaActual = contrasenaActual;
    }

    public String getNuevaContrasenia() {
        return nuevaContrasenia;
    }
    public void setNuevaContrasenia(String nuevaContrasenia) {
        this.nuevaContrasenia = nuevaContrasenia;
    }
}

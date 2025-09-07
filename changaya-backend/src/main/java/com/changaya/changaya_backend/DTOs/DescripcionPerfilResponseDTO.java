package com.changaya.changaya_backend.DTOs;

public class DescripcionPerfilResponseDTO {
    private String descripcion;

    public DescripcionPerfilResponseDTO() {}

    public DescripcionPerfilResponseDTO(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}


package com.changaya.changaya_backend.DTOs;

public class DescripcionPerfilRequestDTO {
    private String descripcion;

    public DescripcionPerfilRequestDTO() {}

    public DescripcionPerfilRequestDTO(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }
}


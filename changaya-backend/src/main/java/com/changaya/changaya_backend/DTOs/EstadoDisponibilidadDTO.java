package com.changaya.changaya_backend.DTOs;

public class EstadoDisponibilidadDTO {
    private Long idUsuario;
    private Boolean disponible; // true = Disponible, false = Changueando

    public EstadoDisponibilidadDTO() {}

    public EstadoDisponibilidadDTO(Long idUsuario, Boolean disponible) {
        this.idUsuario = idUsuario;
        this.disponible = disponible;
    }

    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public Boolean getDisponible() {
        return disponible;
    }

    public void setDisponible(Boolean disponible) {
        this.disponible = disponible;
    }
}

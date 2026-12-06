package com.changaya.changaya_backend.DTOs;

/** RF28: coordenadas que manda la app (PUT /api/usuarios/ubicacion). */
public class UbicacionDTO {

    private Double latitud;
    private Double longitud;

    public UbicacionDTO() {
    }

    public UbicacionDTO(Double latitud, Double longitud) {
        this.latitud = latitud;
        this.longitud = longitud;
    }

    public Double getLatitud() {
        return latitud;
    }

    public void setLatitud(Double latitud) {
        this.latitud = latitud;
    }

    public Double getLongitud() {
        return longitud;
    }

    public void setLongitud(Double longitud) {
        this.longitud = longitud;
    }
}

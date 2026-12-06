package com.changaya.changaya_backend.DTOs;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class ChangaResumenDTO {

    private Long idChanga;
    private String titulo;
    private String descripcion;
    private String creadorChanga;
    private String tipoChanga;
    private String rubro;
    private String ubicacion;
    private BigDecimal presupuesto;
    private String estado;
    private LocalDateTime fechaPublicacion;
    private Long idUsuarioCreador;

    //Constructor completo
    public ChangaResumenDTO(Long idChanga, String titulo, String descripcion, String creadorChanga, String tipoChanga, String rubro,
            String ubicacion, BigDecimal presupuesto, LocalDateTime fechaPublicacion, String estado, Long idUsuarioCreador) {
        this.idChanga = idChanga;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.creadorChanga = creadorChanga;
        this.tipoChanga = tipoChanga;
        this.rubro = rubro;
        this.ubicacion = ubicacion;
        this.presupuesto = presupuesto;
        this.fechaPublicacion = fechaPublicacion;
        this.estado = estado;
        this.idUsuarioCreador = idUsuarioCreador;
    }

    // Getters y Setters
    public Long getIdChanga() {
        return idChanga;
    }

    public void setIdChanga(Long idChanga) {
        this.idChanga = idChanga;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getCreadorChanga() {
        return creadorChanga;
    }

    public void setCreadorChanga(String creadorChanga) {
        this.creadorChanga = creadorChanga;
    }

    public String getTipoChanga() {
        return tipoChanga;
    }

    public void setTipoChanga(String tipoChanga) {
        this.tipoChanga = tipoChanga;
    }

    public String getRubro() {
        return rubro;
    }

    public void setRubro(String rubro) {
        this.rubro = rubro;
    }

    public String getUbicacion() {
        return ubicacion;
    }

    public void setUbicacion(String ubicacion) {
        this.ubicacion = ubicacion;
    }

    public BigDecimal getPresupuesto() {
        return presupuesto;
    }

    public void setPresupuesto(BigDecimal presupuesto) {
        this.presupuesto = presupuesto;
    }

    public LocalDateTime getFechaPublicacion() {
        return fechaPublicacion;
    }

    public void setFechaPublicacion(LocalDateTime fechaPublicacion) {
        this.fechaPublicacion = fechaPublicacion;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public Long getIdUsuarioCreador() {
        return idUsuarioCreador;
    }

    public void setIdUsuarioCreador(Long idUsuarioCreador) {
        this.idUsuarioCreador = idUsuarioCreador;
    }
    // RF28: en los listados la ubicación va siempre aproximada (GeoUtil.aproximar).
    // Se cargan con setters para no cambiar el constructor de arriba.
    private Double latitudAproximada;
    private Double longitudAproximada;
    // Distancia en km desde quien pide (null si no se sabe dónde está).
    private Double distanciaKm;

    public Double getLatitudAproximada() {
        return latitudAproximada;
    }

    public void setLatitudAproximada(Double latitudAproximada) {
        this.latitudAproximada = latitudAproximada;
    }

    public Double getLongitudAproximada() {
        return longitudAproximada;
    }

    public void setLongitudAproximada(Double longitudAproximada) {
        this.longitudAproximada = longitudAproximada;
    }

    public Double getDistanciaKm() {
        return distanciaKm;
    }

    public void setDistanciaKm(Double distanciaKm) {
        this.distanciaKm = distanciaKm;
    }

}

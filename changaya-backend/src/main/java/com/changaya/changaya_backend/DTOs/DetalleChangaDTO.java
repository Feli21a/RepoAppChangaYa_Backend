package com.changaya.changaya_backend.DTOs;

import java.math.BigDecimal;

public class DetalleChangaDTO {

    private Long idChanga;
    private String titulo;
    private String descripcion;
    private String rubro;
    private String ubicacion;
    private BigDecimal presupuesto;
    private String tipoChanga;
    private String nombreCliente;
    private String fotoClienteUrl;
    private String distancia;
    private String estado;

    public DetalleChangaDTO() {
    }

    public DetalleChangaDTO(Long idChanga, String titulo, String descripcion, String rubro, String ubicacion,
                            BigDecimal presupuesto, String tipoChanga, String nombreCliente, String fotoClienteUrl,
                            String distancia, String estado) {
        this.idChanga = idChanga;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.rubro = rubro;
        this.ubicacion = ubicacion;
        this.presupuesto = presupuesto;
        this.tipoChanga = tipoChanga;
        this.nombreCliente = nombreCliente;
        this.fotoClienteUrl = fotoClienteUrl;
        this.distancia = distancia;
        this.estado = estado;
    }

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

    public String getTipoChanga() {
        return tipoChanga;
    }

    public void setTipoChanga(String tipoChanga) {
        this.tipoChanga = tipoChanga;
    }

    public String getNombreCliente() {
        return nombreCliente;
    }

    public void setNombreCliente(String nombreCliente) {
        this.nombreCliente = nombreCliente;
    }

    public String getFotoClienteUrl() {
        return fotoClienteUrl;
    }

    public void setFotoClienteUrl(String fotoClienteUrl) {
        this.fotoClienteUrl = fotoClienteUrl;
    }

    public String getDistancia() {
        return distancia;
    }

    public void setDistancia(String distancia) {
        this.distancia = distancia;
    }

    public String getEstado() {
        return estado;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }
}

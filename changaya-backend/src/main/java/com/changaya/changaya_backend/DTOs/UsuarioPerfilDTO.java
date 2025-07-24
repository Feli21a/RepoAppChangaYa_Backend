package com.changaya.changaya_backend.DTOs;

import java.util.List;

public class UsuarioPerfilDTO {

    private Long idUsuario;
    private String email;
    private String nombreCompleto;
    private String nombreUsuario;
    private int edad;
    private String pais;
    private double valoracion;
    private String descripcionPerfil;
    private String imagenPerfilUrl;
    private String tipoCuenta;
    private List<String> rubros; // Nuevo campo

    public UsuarioPerfilDTO(Long idUsuario, String email, String nombreCompleto,
            String nombreUsuario, int edad, String pais, double valoracion,
            String descripcionPerfil, String imagenPerfilUrl, String tipoCuenta,
            List<String> rubros) {
        this.idUsuario = idUsuario;
        this.email = email;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.edad = edad;
        this.pais = pais;
        this.valoracion = valoracion;
        this.descripcionPerfil = descripcionPerfil;
        this.imagenPerfilUrl = imagenPerfilUrl;
        this.tipoCuenta = tipoCuenta;
        this.rubros = rubros;
    }

    // Getters y setters
    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = nombreCompleto;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public int getEdad() {
        return edad;
    }

    public void setEdad(int edad) {
        this.edad = edad;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public double getValoracion() {
        return valoracion;
    }

    public void setValoracion(double valoracion) {
        this.valoracion = valoracion;
    }

    public String getDescripcionPerfil() {
        return descripcionPerfil;
    }

    public void setDescripcionPerfil(String descripcionPerfil) {
        this.descripcionPerfil = descripcionPerfil;
    }

    public String getImagenPerfilUrl() {
        return imagenPerfilUrl;
    }

    public void setImagenPerfilUrl(String imagenPerfilUrl) {
        this.imagenPerfilUrl = imagenPerfilUrl;
    }

    public String getTipoCuenta() {
        return tipoCuenta;
    }

    public void setTipoCuenta(String tipoCuenta) {
        this.tipoCuenta = tipoCuenta;
    }

    public List<String> getRubros() {
        return rubros;
    }

    public void setRubros(List<String> rubros) {
        this.rubros = rubros;
    }

}

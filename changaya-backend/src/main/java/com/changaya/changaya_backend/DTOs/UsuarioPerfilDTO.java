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
    private String tipoCuenta;
    private List<String> rubros; // Nuevo campo
    private String urlImagenPerfil;
    private List<String> urlsPortafolio;
    private boolean verificado;
    private String fechaRegistro; // "aaaa-mm-dd"; null si no se guardó
    private long changasRealizadas; // finalizadas: hechas (changuero) o contratadas (cliente)

    public UsuarioPerfilDTO(Long idUsuario, String email, String nombreCompleto,
            String nombreUsuario, int edad, String pais, double valoracion,
            String descripcionPerfil, String urlImagenPerfil, String tipoCuenta,
            List<String> rubros, List<String> urlsPortafolio, boolean verificado,
            String fechaRegistro, long changasRealizadas) {
        this.fechaRegistro = fechaRegistro;
        this.changasRealizadas = changasRealizadas;
        this.idUsuario = idUsuario;
        this.email = email;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.edad = edad;
        this.pais = pais;
        this.valoracion = valoracion;
        this.descripcionPerfil = descripcionPerfil;
        this.urlImagenPerfil = urlImagenPerfil;
        this.tipoCuenta = tipoCuenta;
        this.rubros = rubros;
        this.urlsPortafolio = urlsPortafolio;
        this.verificado = verificado;
    }

    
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

    public String getUrlImagenPerfil() {
        return urlImagenPerfil;
    }

    public void setUrlImagenPerfil(String urlImagenPerfil) {
        this.urlImagenPerfil = urlImagenPerfil;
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

    public List<String> getUrlsPortafolio() {
        return urlsPortafolio;
    }

    public void setUrlsPortafolio(List<String> urlsPortafolio) {
        this.urlsPortafolio = urlsPortafolio;

    }

    public boolean isVerificado() {
        return verificado;
    }

    public void setVerificado(boolean verificado) {
        this.verificado = verificado;
    }

    public String getFechaRegistro() {
        return fechaRegistro;
    }

    public void setFechaRegistro(String fechaRegistro) {
        this.fechaRegistro = fechaRegistro;
    }

    public long getChangasRealizadas() {
        return changasRealizadas;
    }

    public void setChangasRealizadas(long changasRealizadas) {
        this.changasRealizadas = changasRealizadas;
    }
}

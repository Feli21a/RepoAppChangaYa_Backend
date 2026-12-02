package com.changaya.changaya_backend.DTOs;

import java.math.BigDecimal;
import java.util.List;

public class PerfilPublicoDTO {

    private Long idUsuario;
    private String nombreCompleto;
    private String nombreUsuario;
    private BigDecimal promedioValoracion;
    private String descripcion;
    private List<String> rubros;
    private int edad; 
    private String pais; 
    private String urlImagenPerfil;
    private List<String> urlsPortafolio;
    private String rol;
    private boolean verificado;
    private String fechaRegistro; // "aaaa-mm-dd"; null si no se guardó
    private long changasRealizadas; // finalizadas: hechas (changuero) o contratadas (cliente)

    public PerfilPublicoDTO(Long idUsuario, String nombreCompleto, String nombreUsuario,
            BigDecimal promedioValoracion, String descripcion, List<String> rubros,
            int edad, String pais, String urlImagenPerfil, List<String> urlsPortafolio, String rol, boolean verificado,
            String fechaRegistro, long changasRealizadas) {
        this.fechaRegistro = fechaRegistro;
        this.changasRealizadas = changasRealizadas;
        this.idUsuario = idUsuario;
        this.nombreCompleto = nombreCompleto;
        this.nombreUsuario = nombreUsuario;
        this.promedioValoracion = promedioValoracion;
        this.descripcion = descripcion;
        this.rubros = rubros;
        this.edad = edad;
        this.pais = pais;
        this.urlImagenPerfil = urlImagenPerfil;
        this.urlsPortafolio = urlsPortafolio;
        this.rol = rol;
        this.verificado = verificado;
    }

    
    public Long getIdUsuario() {
        return idUsuario;
    }

    public void setIdUsuario(Long idUsuario) {
        this.idUsuario = idUsuario;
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

    public BigDecimal getPromedioValoracion() {
        return promedioValoracion;
    }

    public void setPromedioValoracion(BigDecimal promedioValoracion) {
        this.promedioValoracion = promedioValoracion;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<String> getRubros() {
        return rubros;
    }

    public void setRubros(List<String> rubros) {
        this.rubros = rubros;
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

    public String getUrlImagenPerfil() {
        return urlImagenPerfil;
    }

    public void setUrlImagenPerfil(String urlImagenPerfil) {
        this.urlImagenPerfil = urlImagenPerfil;
    }

    public List<String> getUrlsPortafolio() {
        return urlsPortafolio;
    }

    public void setUrlsPortafolio(List<String> urlsPortafolio) {
        this.urlsPortafolio = urlsPortafolio;
    }

    public String getRol() {
        return rol;
    }

    public void setRol(String rol) {
        this.rol = rol;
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

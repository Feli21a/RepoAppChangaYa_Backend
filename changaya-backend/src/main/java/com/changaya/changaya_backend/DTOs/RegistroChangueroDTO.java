package com.changaya.changaya_backend.DTOs;

import java.time.LocalDate;
import java.util.List;

public class RegistroChangueroDTO {
    // === Datos personales ===
    private String cedula;
    private String nombre;
    private String apellido;
    private String genero;
    private LocalDate fechaNacimiento;
    private String pais;
    private String telefono;

    // === Datos de acceso ===
    private String nombreUsuario;
    private String email;
    private String contrasena;

    // === Datos del changuero ===
    private String descripcion;
    private List<Long> rubrosSeleccionados;

    // Getters y Setters

    public String getCedula() {
        return cedula;
    }

    public void setCedula(String cedula) {
        this.cedula = cedula;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellido() {
        return apellido;
    }

    public void setApellido(String apellido) {
        this.apellido = apellido;
    }

    public String getGenero() {
        return genero;
    }

    public void setGenero(String genero) {
        this.genero = genero;
    }

    public LocalDate getFechaNacimiento() {
        return fechaNacimiento;
    }

    public void setFechaNacimiento(LocalDate fechaNacimiento) {
        this.fechaNacimiento = fechaNacimiento;
    }

    public String getPais() {
        return pais;
    }

    public void setPais(String pais) {
        this.pais = pais;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public String getNombreUsuario() {
        return nombreUsuario;
    }

    public void setNombreUsuario(String nombreUsuario) {
        this.nombreUsuario = nombreUsuario;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getContrasena() {
        return contrasena;
    }

    public void setContrasena(String contrasena) {
        this.contrasena = contrasena;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public List<Long> getRubrosSeleccionados() {
        return rubrosSeleccionados;
    }

    public void setRubrosSeleccionados(List<Long> rubrosSeleccionados) {
        this.rubrosSeleccionados = rubrosSeleccionados;
    }
}

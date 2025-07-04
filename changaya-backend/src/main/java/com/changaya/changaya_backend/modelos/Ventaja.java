package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "ventaja")
public class Ventaja {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ventaja")
    private Long idVentaja;

    @Column(nullable = false, unique = true)
    private String nombre;

    private String descripcion;

    private String tipo;

    // === Constructor vacío requerido por JPA ===
    public Ventaja() {}

    // === Constructor con todos los campos ===
    public Ventaja(Long id, String nombre, String descripcion, String tipo) {
        this.idVentaja = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.tipo = tipo;
    }

    // === Getters y Setters ===
    public Long getIdVentaja() {
        return idVentaja;
    }

    public void setIdVentaja(Long id) {
        this.idVentaja = id;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getTipo() {
        return tipo;
    }

    public void setTipo(String tipo) {
        this.tipo = tipo;
    }
}
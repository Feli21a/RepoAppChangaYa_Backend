package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "rubro")
public class Rubro {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_rubro")
    private Long idRubro;

    @Column(nullable = false, unique = true)
    private String nombre;

    @Column(columnDefinition = "TEXT") // 🔹 nueva columna en la BD
    private String descripcion;

    // === Constructor vacío ===
    public Rubro() {
    }

    // === Constructor completo ===
    public Rubro(Long id, String nombre, String descripcion) {
        this.idRubro = id;
        this.nombre = nombre;
        this.descripcion = descripcion;
    }

    // === Getters y Setters ===
    public Long getIdRubro() {
        return idRubro;
    }

    public void setIdRubro(Long id) {
        this.idRubro = id;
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
}

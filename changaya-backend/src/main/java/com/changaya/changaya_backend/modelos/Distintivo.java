package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "distintivo")
public class Distintivo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_distintivo")
    private Long idDistintivo;

    @Column(name = "nombre", nullable = false, unique = true, length = 255)
    private String nombre;

    @Column(name = "descripcion", columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "icono_url", columnDefinition = "TEXT")
    private String iconoUrl;

    @Column(name = "tipo")
    private String tipo;

    // === Constructores ===
    public Distintivo() {}

    public Distintivo(String nombre, String descripcion, String iconoUrl, String tipo) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.iconoUrl = iconoUrl;
        this.tipo = tipo;
    }

    // === Getters y Setters ===
    public Long getIdDistintivo() { return idDistintivo; }
    public void setIdDistintivo(Long idDistintivo) { this.idDistintivo = idDistintivo; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public String getIconoUrl() { return iconoUrl; }
    public void setIconoUrl(String iconoUrl) { this.iconoUrl = iconoUrl; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
}

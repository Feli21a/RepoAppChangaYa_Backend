package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import com.changaya.changaya_backend.enums.TipoImagen;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "imagen")
public class Imagen {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_imagen")
    private Long idImagen;

    @Column(nullable = false)
    private String url;

    private String descripcion;

    @Column(name = "fecha_subida")
    private LocalDateTime fechaSubida;

    @OneToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false)
    private TipoImagen tipo;

    // === Constructor vacío ===
    public Imagen() {
    }

    // === Constructor completo ===
    public Imagen(Long id, String url, String descripcion, LocalDateTime fechaSubida, Usuario usuario, TipoImagen tipo) {
        this.idImagen = id;
        this.url = url;
        this.descripcion = descripcion;
        this.fechaSubida = fechaSubida;
        this.usuario = usuario;
        this.tipo = tipo;
    }

    // === Getters y Setters ===
    public Long getIdImagen() {
        return idImagen;
    }

    public void setIdImagen(Long id) {
        this.idImagen = id;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public LocalDateTime getFechaSubida() {
        return fechaSubida;
    }

    public void setFechaSubida(LocalDateTime fechaSubida) {
        this.fechaSubida = fechaSubida;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }

    public TipoImagen getTipo() {
        return tipo;
    }

    public void setTipo(TipoImagen tipo) {
        this.tipo = tipo;
    }

}

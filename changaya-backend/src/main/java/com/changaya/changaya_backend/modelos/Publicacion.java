package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "publicacion")
public class Publicacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_publicacion")
    private Long idPublicacion;

    @ManyToOne
    @JoinColumn(name = "id_usuario", nullable = false)
    private Usuario usuario;

    @Column(nullable = false)
    private String titulo;

    @Column(nullable = false)
    private String descripcion;

    @Column(name = "fecha_publicacion")
    private LocalDateTime fechaPublicacion;

    private String ubicacion;

    private Boolean visible;

    @ManyToOne
    @JoinColumn(name = "id_changa")
    private Changa changa;

    @Column(nullable = false)
    private String estado;

    @Column(name = "fecha_limite")
    private LocalDateTime fechaLimite;

    // === Constructor vacío ===
    public Publicacion() {}

    // === Constructor completo ===
    public Publicacion(Long id, Usuario usuario, String titulo, String descripcion,
                       LocalDateTime fechaPublicacion, String ubicacion,
                       Boolean visible, Changa changa, String estado, LocalDateTime fechaLimite) {
        this.idPublicacion = id;
        this.usuario = usuario;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.fechaPublicacion = fechaPublicacion;
        this.ubicacion = ubicacion;
        this.visible = visible;
        this.changa = changa;
        this.estado = estado;
        this.fechaLimite = fechaLimite;
    }

    // === Getters y Setters ===
    public Long getIdPublicacion() { return idPublicacion; }
    public void setIdPublicacion(Long id) { this.idPublicacion = id; }

    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDateTime fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }

    public String getUbicacion() { return ubicacion; }
    public void setUbicacion(String ubicacion) { this.ubicacion = ubicacion; }

    public Boolean getVisible() { return visible; }
    public void setVisible(Boolean visible) { this.visible = visible; }

    public Changa getChanga() { return changa; }
    public void setChanga(Changa changa) { this.changa = changa; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }

    public LocalDateTime getFechaLimite() { return fechaLimite; }
    public void setFechaLimite(LocalDateTime fechaLimite) { this.fechaLimite = fechaLimite; }
}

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
@Table(name = "denuncia")
public class Denuncia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_denuncia")
    private Long idDenuncia;

    @ManyToOne
    @JoinColumn(name = "id_denunciante", nullable = false)
    private Usuario denunciante;

    @ManyToOne
    @JoinColumn(name = "id_denunciado")
    private Usuario denunciado;

    @ManyToOne
    @JoinColumn(name = "id_publicacion")
    private Publicacion publicacion;

    @ManyToOne
    @JoinColumn(name = "id_comentario")
    private Comentario comentario;

    @ManyToOne
    @JoinColumn(name = "id_imagen")
    private Imagen imagen;

    @Column(name = "tipo", nullable = false, length = 100)
    private String tipo;

    @Column(name = "descripcion", nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "fecha_denuncia")
    private LocalDateTime fechaDenuncia;

    @Column(name = "estado", length = 50)
    private String estado;

    // === Constructores ===
    public Denuncia() {}

    public Denuncia(Usuario denunciante, Usuario denunciado, Publicacion publicacion, Comentario comentario,
                    Imagen imagen, String tipo, String descripcion, LocalDateTime fechaDenuncia, String estado) {
        this.denunciante = denunciante;
        this.denunciado = denunciado;
        this.publicacion = publicacion;
        this.comentario = comentario;
        this.imagen = imagen;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.fechaDenuncia = fechaDenuncia;
        this.estado = estado;
    }

    // === Getters y Setters ===
    public Long getIdDenuncia() { return idDenuncia; }
    public void setIdDenuncia(Long idDenuncia) { this.idDenuncia = idDenuncia; }

    public Usuario getDenunciante() { return denunciante; }
    public void setDenunciante(Usuario denunciante) { this.denunciante = denunciante; }

    public Usuario getDenunciado() { return denunciado; }
    public void setDenunciado(Usuario denunciado) { this.denunciado = denunciado; }

    public Publicacion getPublicacion() { return publicacion; }
    public void setPublicacion(Publicacion publicacion) { this.publicacion = publicacion; }

    public Comentario getComentario() { return comentario; }
    public void setComentario(Comentario comentario) { this.comentario = comentario; }

    public Imagen getImagen() { return imagen; }
    public void setImagen(Imagen imagen) { this.imagen = imagen; }

    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }

    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }

    public LocalDateTime getFechaDenuncia() { return fechaDenuncia; }
    public void setFechaDenuncia(LocalDateTime fechaDenuncia) { this.fechaDenuncia = fechaDenuncia; }

    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
}

package com.changaya.changaya_backend.modelos;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat")
public class Chat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_chat")
    private Long idChat;

    @ManyToOne
    @JoinColumn(name = "id_publicacion", nullable = false)
    private Publicacion publicacion;

    @ManyToOne
    @JoinColumn(name = "id_creadorChanga")
    private Usuario creadorChanga;

    @ManyToOne
    @JoinColumn(name = "id_postulado")
    private Usuario postulado;

    // === Constructores ===
    public Chat() {}

    public Chat(Publicacion publicacion, Usuario creadorChanga, Usuario postulado) {
        this.publicacion = publicacion;
        this.creadorChanga = creadorChanga;
        this.postulado = postulado;
    }

    // === Getters y Setters ===
    public Long getIdChat() { return idChat; }
    public void setIdChat(Long idChat) { this.idChat = idChat; }

    public Publicacion getPublicacion() { return publicacion; }
    public void setPublicacion(Publicacion publicacion) { this.publicacion = publicacion; }

    public Usuario getCreadorChanga() { return creadorChanga; }
    public void setCreadorChanga(Usuario creadorChanga) { this.creadorChanga = creadorChanga; }

    public Usuario getPostulado() { return postulado; }
    public void setPostulado(Usuario postulado) { this.postulado = postulado; }
}

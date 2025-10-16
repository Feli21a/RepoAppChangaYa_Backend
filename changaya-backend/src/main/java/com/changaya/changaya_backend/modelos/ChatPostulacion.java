package com.changaya.changaya_backend.modelos;

import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "chat_postulacion")
public class ChatPostulacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_chat_postulacion")
    private Long idChatPostulacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_postulacion", nullable = false)
    @JsonIgnoreProperties({"changaTradicional"}) // evita recursión infinita
    private Postulacion postulacion;

    @OneToMany(mappedBy = "chatPostulacion", cascade = CascadeType.ALL, orphanRemoval = true)
    @JsonIgnoreProperties("chatPostulacion")
    private List<Mensaje> mensajes = new ArrayList<>();

    @Column(nullable = false)
    private Boolean activo = true;

    public ChatPostulacion() {
    }

    public ChatPostulacion(Postulacion postulacion) {
        this.postulacion = postulacion;
        this.activo = true;
    }

    // === Getters y Setters ===
    public Long getIdChatPostulacion() {
        return idChatPostulacion;
    }

    public void setIdChatPostulacion(Long idChatPostulacion) {
        this.idChatPostulacion = idChatPostulacion;
    }

    public Postulacion getPostulacion() {
        return postulacion;
    }

    public void setPostulacion(Postulacion postulacion) {
        this.postulacion = postulacion;
    }

    public List<Mensaje> getMensajes() {
        return mensajes;
    }

    public void setMensajes(List<Mensaje> mensajes) {
        this.mensajes = mensajes;
    }

    public Boolean getActivo() {
        return activo;
    }

    public void setActivo(Boolean activo) {
        this.activo = activo;
    }
}

package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import com.changaya.changaya_backend.enums.TipoMensaje;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "mensaje")
public class Mensaje {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_mensaje")
    private Long idMensaje;

    @ManyToOne
    @JoinColumn(name = "id_chat", nullable = true)
    private Chat chat;

    @ManyToOne
    @JoinColumn(name = "id_chat_postulacion", nullable = true) // ✅ explícito
    private ChatPostulacion chatPostulacion;

    @ManyToOne
    @JoinColumn(name = "id_remitente")
    private Usuario remitente;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_mensaje", nullable = false, length = 40)
    private TipoMensaje tipoMensaje = TipoMensaje.MENSAJE;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String contenido;

    @Column(name = "fecha_envio", nullable = false)
    private LocalDateTime fechaEnvio;

    @Column(name = "leido", nullable = false)
    private Boolean leido = false;

    @Column(name = "estado_entrega", nullable = false, length = 20)
    private String estadoEntrega = "ENTREGADO";

    // === Constructores ===
    public Mensaje() {
    }

    public Mensaje(Chat chat, Usuario remitente, String contenido, String estadoEntrega) {
        this.chat = chat;
        this.remitente = remitente;
        this.contenido = contenido;
        this.fechaEnvio = LocalDateTime.now();
        this.estadoEntrega = estadoEntrega;
        this.tipoMensaje = TipoMensaje.MENSAJE;
    }

    public Mensaje(Chat chat, Usuario remitente, String contenido, String estadoEntrega, TipoMensaje tipoMensaje) {
        this.chat = chat;
        this.remitente = remitente;
        this.contenido = contenido;
        this.fechaEnvio = LocalDateTime.now();
        this.estadoEntrega = estadoEntrega;
        this.tipoMensaje = tipoMensaje;
    }

    public Mensaje(ChatPostulacion chatPostulacion, Usuario remitente, String contenido, String estadoEntrega) {
        this.chatPostulacion = chatPostulacion;
        this.remitente = remitente;
        this.contenido = contenido;
        this.fechaEnvio = LocalDateTime.now();
        this.estadoEntrega = estadoEntrega;
        this.tipoMensaje = TipoMensaje.MENSAJE;
    }

    // === Getters y Setters ===
    public Long getIdMensaje() {
        return idMensaje;
    }

    public void setIdMensaje(Long idMensaje) {
        this.idMensaje = idMensaje;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public ChatPostulacion getChatPostulacion() {
        return chatPostulacion;
    }

    public void setChatPostulacion(ChatPostulacion chatPostulacion) {
        this.chatPostulacion = chatPostulacion;
    }

    public Usuario getRemitente() {
        return remitente;
    }

    public void setRemitente(Usuario remitente) {
        this.remitente = remitente;
    }

    public TipoMensaje getTipoMensaje() {
        return tipoMensaje;
    }

    public void setTipoMensaje(TipoMensaje tipoMensaje) {
        this.tipoMensaje = tipoMensaje;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }

    public LocalDateTime getFechaEnvio() {
        return fechaEnvio;
    }

    public void setFechaEnvio(LocalDateTime fechaEnvio) {
        this.fechaEnvio = fechaEnvio;
    }

    public Boolean getLeido() {
        return leido;
    }

    public void setLeido(Boolean leido) {
        this.leido = leido;
    }

    public String getEstadoEntrega() {
        return estadoEntrega;
    }

    public void setEstadoEntrega(String estadoEntrega) {
        this.estadoEntrega = estadoEntrega;
    }
}

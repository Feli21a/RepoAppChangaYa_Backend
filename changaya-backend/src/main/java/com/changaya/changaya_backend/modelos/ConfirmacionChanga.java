package com.changaya.changaya_backend.modelos;

import java.time.LocalDateTime;

import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class ConfirmacionChanga {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idConfirmacion;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_changa", nullable = false)
    private Changa changa;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "id_chat", nullable = false, unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Chat chat;

    @Column(nullable = false)
    private boolean clienteConfirmo = false;

    @Column(nullable = false)
    private boolean changueroConfirmo = false;

    @Column(nullable = false)
    private boolean cancelada = false;

    @Column(nullable = false)
    private boolean completada = false;

    @Column(nullable = false, updatable = false)
    private LocalDateTime fechaCreacion = LocalDateTime.now();

    // ✅ Constructor vacío
    public ConfirmacionChanga() {
    }

    // ✅ Constructor auxiliar
    public ConfirmacionChanga(Changa changa, Chat chat) {
        this.changa = changa;
        this.chat = chat;
        this.fechaCreacion = LocalDateTime.now();
    }

    // ✅ Getters y Setters
    public Long getIdConfirmacion() {
        return idConfirmacion;
    }

    public void setIdConfirmacion(Long idConfirmacion) {
        this.idConfirmacion = idConfirmacion;
    }

    public Changa getChanga() {
        return changa;
    }

    public void setChanga(Changa changa) {
        this.changa = changa;
    }

    public Chat getChat() {
        return chat;
    }

    public void setChat(Chat chat) {
        this.chat = chat;
    }

    public boolean isClienteConfirmo() {
        return clienteConfirmo;
    }

    public void setClienteConfirmo(boolean clienteConfirmo) {
        this.clienteConfirmo = clienteConfirmo;
    }

    public boolean isChangueroConfirmo() {
        return changueroConfirmo;
    }

    public void setChangueroConfirmo(boolean changueroConfirmo) {
        this.changueroConfirmo = changueroConfirmo;
    }

    public boolean isCancelada() {
        return cancelada;
    }

    public void setCancelada(boolean cancelada) {
        this.cancelada = cancelada;
    }

    public boolean isCompletada() {
        return completada;
    }

    public void setCompletada(boolean completada) {
        this.completada = completada;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }

    public void setFechaCreacion(LocalDateTime fechaCreacion) {
        this.fechaCreacion = fechaCreacion;
    }
}

package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

import com.changaya.changaya_backend.modelos.ConfirmacionChanga;

public class ConfirmacionChangaDTO {

    private Long idConfirmacion;
    private Long idChanga;
    private boolean clienteConfirmo;
    private boolean changueroConfirmo;
    private boolean cancelada;
    private boolean completada;
    private LocalDateTime fechaCreacion;

    public ConfirmacionChangaDTO(ConfirmacionChanga c) {
        this.idConfirmacion = c.getIdConfirmacion();
        this.idChanga = c.getChanga().getIdChanga();
        this.clienteConfirmo = c.isClienteConfirmo();
        this.changueroConfirmo = c.isChangueroConfirmo();
        this.cancelada = c.isCancelada();
        this.completada = c.isCompletada();
        this.fechaCreacion = c.getFechaCreacion();
    }

    // Getters Set
    public Long getIdConfirmacion() {
        return idConfirmacion;
    }

    public Long getIdChanga() {
        return idChanga;
    }

    public boolean isClienteConfirmo() {
        return clienteConfirmo;
    }

    public boolean isChangueroConfirmo() {
        return changueroConfirmo;
    }

    public boolean isCancelada() {
        return cancelada;
    }

    public boolean isCompletada() {
        return completada;
    }

    public LocalDateTime getFechaCreacion() {
        return fechaCreacion;
    }
}

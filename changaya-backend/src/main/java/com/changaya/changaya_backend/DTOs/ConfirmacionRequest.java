package com.changaya.changaya_backend.DTOs;


public class ConfirmacionRequest {

    private Long idRemitente;
    private boolean acepta;

    public ConfirmacionRequest() {
    }

    public ConfirmacionRequest(Long idRemitente, boolean acepta) {
        this.idRemitente = idRemitente;
        this.acepta = acepta;
    }

    public Long getIdRemitente() {
        return idRemitente;
    }

    public void setIdRemitente(Long idRemitente) {
        this.idRemitente = idRemitente;
    }

    public boolean isAcepta() {
        return acepta;
    }

    public void setAcepta(boolean acepta) {
        this.acepta = acepta;
    }
}

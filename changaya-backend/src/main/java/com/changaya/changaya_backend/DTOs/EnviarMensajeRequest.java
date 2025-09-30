package com.changaya.changaya_backend.DTOs;

public class EnviarMensajeRequest {

    private Long idRemitente;
    private String contenido;

    public Long getIdRemitente() {
        return idRemitente;
    }

    public void setIdRemitente(Long idRemitente) {
        this.idRemitente = idRemitente;
    }

    public String getContenido() {
        return contenido;
    }

    public void setContenido(String contenido) {
        this.contenido = contenido;
    }
}

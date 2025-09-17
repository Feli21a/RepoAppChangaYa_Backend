package com.changaya.changaya_backend.DTOs.IA;

public class ErrorIA {

    private String campo;   // titulo, descripcion, rubro
    private String codigo;  // ej: INVALIDO_CORTO, RUBRO_INCORRECTO
    private String mensaje; // mensaje claro para el usuario

    public String getCampo() {
        return campo;
    }

    public void setCampo(String campo) {
        this.campo = campo;
    }

    public String getCodigo() {
        return codigo;
    }

    public void setCodigo(String codigo) {
        this.codigo = codigo;
    }

    public String getMensaje() {
        return mensaje;
    }

    public void setMensaje(String mensaje) {
        this.mensaje = mensaje;
    }
}

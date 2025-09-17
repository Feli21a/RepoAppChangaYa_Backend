package com.changaya.changaya_backend.DTOs.IA;

import java.util.List;

public class RespuestaIA {

    private boolean valido;
    private List<ErrorIA> errores;

    public boolean isValido() {
        return valido;
    }

    public void setValido(boolean valido) {
        this.valido = valido;
    }

    public List<ErrorIA> getErrores() {
        return errores;
    }

    public void setErrores(List<ErrorIA> errores) {
        this.errores = errores;
    }
}

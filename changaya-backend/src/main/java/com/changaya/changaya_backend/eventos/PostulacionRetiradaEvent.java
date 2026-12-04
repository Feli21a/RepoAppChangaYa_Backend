package com.changaya.changaya_backend.eventos;

/** Un changuero retiró su postulación a una changa tradicional. */
public record PostulacionRetiradaEvent(Long idChanga, Long idChanguero) {
}

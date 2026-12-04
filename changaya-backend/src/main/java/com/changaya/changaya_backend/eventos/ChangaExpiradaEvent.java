package com.changaya.changaya_backend.eventos;

/**
 * RF54: la changa no se tomó a tiempo y pasó a EXPIRADA (Express sin aceptar
 * a las 24 h, Tradicional sin asignar a las 72 h). Sirve para avisarle al
 * cliente que la puede re-publicar.
 */
public record ChangaExpiradaEvent(Long idChanga, Long idCliente, String tipoChanga) {
}

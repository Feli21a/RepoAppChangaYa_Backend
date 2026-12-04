package com.changaya.changaya_backend.eventos;

/** Un usuario recibió una valoración. */
public record ValoracionRecibidaEvent(Long idValoracion, Long idReceptor) {
}

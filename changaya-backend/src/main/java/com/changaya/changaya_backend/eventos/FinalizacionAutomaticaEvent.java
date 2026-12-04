package com.changaya.changaya_backend.eventos;

/**
 * RF55: el cliente no respondió a tiempo y el sistema dio la changa por
 * finalizada. Además se publica el ChangaEstadoCambiadoEvent de siempre; este
 * sirve para avisar con un texto propio ("se confirmó automáticamente").
 */
public record FinalizacionAutomaticaEvent(Long idChanga, Long idCliente, Long idChanguero) {
}

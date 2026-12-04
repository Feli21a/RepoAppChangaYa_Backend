package com.changaya.changaya_backend.eventos;

/**
 * La changa tiene changuero: el cliente eligió un postulante (tradicional) o
 * el changuero aceptó una express.
 */
public record ChangaAsignadaEvent(Long idChanga, Long idCliente, Long idChanguero) {
}

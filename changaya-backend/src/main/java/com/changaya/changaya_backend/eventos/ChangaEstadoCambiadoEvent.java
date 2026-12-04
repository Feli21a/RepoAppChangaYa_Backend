package com.changaya.changaya_backend.eventos;

import com.changaya.changaya_backend.enums.EstadoChanga;

/**
 * Cambió el estado de una changa. estadoAnterior es null cuando la changa se
 * acaba de crear.
 */
public record ChangaEstadoCambiadoEvent(Long idChanga, EstadoChanga estadoAnterior, EstadoChanga estadoNuevo) {
}

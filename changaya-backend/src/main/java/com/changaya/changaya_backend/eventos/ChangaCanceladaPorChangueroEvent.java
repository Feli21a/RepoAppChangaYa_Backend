package com.changaya.changaya_backend.eventos;

import com.changaya.changaya_backend.enums.MotivoCancelacion;

/**
 * RF13: el changuero asignado canceló la changa. La changa volvió a ACTIVA
 * (la pueden tomar otros) y el chat con ese changuero quedó cerrado. Sirve
 * para avisarle al cliente con el motivo.
 */
public record ChangaCanceladaPorChangueroEvent(
        Long idChanga, Long idCliente, Long idChanguero, MotivoCancelacion motivo) {
}

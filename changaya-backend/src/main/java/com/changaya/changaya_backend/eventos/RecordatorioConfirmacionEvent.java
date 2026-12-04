package com.changaya.changaya_backend.eventos;

import java.time.LocalDateTime;

/**
 * RF55: la changa lleva un tiempo esperando que el cliente confirme que
 * terminó. Se publica una sola vez por solicitud de finalización; el módulo de
 * notificaciones decide a quién avisar (al cliente para que confirme y/o al
 * changuero de que sigue pendiente). Pasada {@code fechaLimite} se confirma sola.
 */
public record RecordatorioConfirmacionEvent(
        Long idChanga, Long idCliente, Long idChanguero, LocalDateTime fechaLimite) {
}

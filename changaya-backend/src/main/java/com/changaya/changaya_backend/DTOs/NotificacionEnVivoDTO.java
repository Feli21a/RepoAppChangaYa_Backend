package com.changaya.changaya_backend.DTOs;

/**
 * RF26: lo que se manda por WebSocket a {@code /topic/notificaciones/{idUsuario}}
 * cuando llega o se actualiza una notificación: la notificación y cuántas
 * quedan sin leer, para el número de la campana.
 */
public record NotificacionEnVivoDTO(NotificacionDTO notificacion, long noLeidas) {
}

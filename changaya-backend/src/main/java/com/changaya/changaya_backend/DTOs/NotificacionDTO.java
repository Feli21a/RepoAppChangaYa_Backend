package com.changaya.changaya_backend.DTOs;

import java.time.LocalDateTime;

import com.changaya.changaya_backend.modelos.Notificacion;

/** RF26: una notificación tal como la recibe la app. */
public record NotificacionDTO(
        Long idNotificacion,
        String tipo,
        String titulo,
        String mensaje,
        Long idChanga,
        boolean leida,
        LocalDateTime fechaCreacion) {

    public static NotificacionDTO de(Notificacion n) {
        return new NotificacionDTO(n.getIdNotificacion(), n.getTipo(), n.getTitulo(), n.getMensaje(),
                n.getIdChanga(), n.isLeida(), n.getFechaCreacion());
    }
}

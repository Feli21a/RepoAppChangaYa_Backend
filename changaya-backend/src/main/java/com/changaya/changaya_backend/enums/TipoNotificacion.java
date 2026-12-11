package com.changaya.changaya_backend.enums;

/**
 * RF26: qué pasó para que se mande una notificación. Se guarda con
 * {@code name()} en {@code notificacion.tipo}, y la app lo usa para elegir el
 * ícono y a qué pantalla lleva al tocarla.
 */
public enum TipoNotificacion {
    /** Alguien se postuló a una changa tradicional del cliente. */
    POSTULACION_NUEVA,
    /** Un postulante retiró su postulación. */
    POSTULACION_RETIRADA,
    /** Express: el changuero la aceptó. Tradicional: el cliente lo eligió. */
    CHANGA_ASIGNADA,
    /** Los dos confirmaron en el chat y la changa arrancó. */
    CHANGA_EN_CURSO,
    /** El changuero la dio por terminada con foto: el cliente tiene que confirmar. */
    FINALIZACION_SOLICITADA,
    /** El cliente dijo que todavía no terminó. */
    FINALIZACION_RECHAZADA,
    /** RF55: recordatorio al cliente para que confirme. */
    CONFIRMACION_RECORDATORIO,
    /** RF55: pasaron 48 h y la changa se confirmó sola. */
    FINALIZACION_AUTOMATICA,
    /** RF51: la changa terminó y se puede valorar a la otra persona. */
    VALORACION_PENDIENTE,
    /** Alguien te valoró. */
    VALORACION_RECIBIDA,
    /** RF13: el changuero canceló la changa. */
    CHANGA_CANCELADA,
    /** RF54: nadie tomó la changa a tiempo. */
    CHANGA_EXPIRADA,
    /** Se publicó una changa de uno de tus rubros (RF38 le sumará el radio). */
    CHANGA_NUEVA,
    /** Mensaje nuevo en un chat. Uno solo por chat mientras no se lea. */
    MENSAJE
}

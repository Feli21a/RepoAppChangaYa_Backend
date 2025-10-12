package com.changaya.changaya_backend.enums;

/**
 * Define los distintos tipos de mensajes que pueden circular por el sistema de
 * chat. Se utiliza tanto para mensajes normales como para mensajes de sistema
 * (confirmaciones, estado, etc.)
 */
public enum TipoMensaje {

    // 💬 Mensaje de texto normal entre usuarios
    MENSAJE,
    // 📎 Envío de imagen o archivo multimedia
    MULTIMEDIA,
    // 📍 Envío de ubicación geográfica
    UBICACION,
    // 🧾 Referencia a una changa (por ejemplo, cuando el chat se abre desde una publicación)
    REFERENCIA_CHANGA,
    // ✅ Confirmación de inicio de changa (cuando ambos aceptan comenzar)
    CONFIRMACION_CHANGA,
    // ⚙️ Mensaje de sistema (usado internamente para indicar eventos automáticos)
    SISTEMA,
    // 🕓 Mensaje de estado de entrega o lectura
    ESTADO
}

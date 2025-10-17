package com.changaya.changaya_backend.enums;


public enum TipoMensaje {

    //Mensaje de texto normal entre usuarios
    MENSAJE,
    // Envío de imagen o archivo multimedia
    MULTIMEDIA,
    UBICACION,
    //Referencia a una changa (por ejemplo, cuando el chat se abre desde una publicación)
    REFERENCIA_CHANGA,
    //Confirmación de inicio de changa (cuando ambos aceptan comenzar)
    CONFIRMACION_CHANGA,
    //Mensaje de sistema
    SISTEMA,
    //Mensaje de estado de entrega o lectura
    ESTADO
}

package com.changaya.changaya_backend.eventos;

/**
 * RF54: el cliente re-publicó una changa EXPIRADA y volvió a ACTIVA. Además se
 * publica ChangaPublicadaEvent, para que se notifique igual que una nueva.
 */
public record ChangaRepublicadaEvent(Long idChanga, Long idCliente) {
}

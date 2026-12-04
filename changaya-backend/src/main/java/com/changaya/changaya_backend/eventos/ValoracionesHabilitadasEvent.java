package com.changaya.changaya_backend.eventos;

/**
 * RF51: la changa quedó FINALIZADA (la confirmó el cliente o se confirmó sola)
 * y ahora cliente y changuero se pueden valorar entre sí. Sirve para avisarle
 * a cada uno "Valorá a ...". Las pendientes se calculan en
 * ValoracionServicio.obtenerPendientes.
 */
public record ValoracionesHabilitadasEvent(Long idChanga, Long idCliente, Long idChanguero) {
}

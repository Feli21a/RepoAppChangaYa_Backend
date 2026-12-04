package com.changaya.changaya_backend.tareas;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.changaya.changaya_backend.servicios.ChangaServicio;

/**
 * Cierres automáticos de changas, cada cierto tiempo (10 min por defecto):
 *
 * - RF55: recordatorios de confirmación y changas que el cliente no confirmó
 *   a tiempo (pasan a FINALIZADA).
 * - RF54: changas que nadie tomó a tiempo (pasan a EXPIRADA).
 *
 * La lógica está en ChangaServicio; acá solo se dispara. Cada paso va por
 * separado para que, si uno falla, los otros corran igual.
 */
@Component
public class CierreAutomaticoTarea {

    private static final Logger log = LoggerFactory.getLogger(CierreAutomaticoTarea.class);

    private final ChangaServicio changaServicio;

    public CierreAutomaticoTarea(ChangaServicio changaServicio) {
        this.changaServicio = changaServicio;
    }

    @Scheduled(
            fixedDelayString = "${changaya.tareas.intervalo-ms:600000}",
            initialDelayString = "${changaya.tareas.demora-inicial-ms:60000}")
    public void ejecutar() {
        LocalDateTime ahora = LocalDateTime.now();
        int recordatorios = correr("RF55 recordatorios", () -> changaServicio.enviarRecordatoriosConfirmacion(ahora));
        int confirmadas = correr("RF55 confirmación", () -> changaServicio.confirmarFinalizacionesVencidas(ahora));
        int expiradas = correr("RF54 expiración", () -> changaServicio.expirarChangasVencidas(ahora));
        if (recordatorios + confirmadas + expiradas > 0) {
            log.info("Cierre automático: {} recordatorio(s), {} confirmada(s) sola(s), {} expirada(s)",
                    recordatorios, confirmadas, expiradas);
        }
    }

    private static int correr(String paso, java.util.function.IntSupplier accion) {
        try {
            return accion.getAsInt();
        } catch (RuntimeException e) {
            // Que un error no frene los otros pasos ni las próximas ejecuciones.
            log.error("{}: falló", paso, e);
            return 0;
        }
    }
}

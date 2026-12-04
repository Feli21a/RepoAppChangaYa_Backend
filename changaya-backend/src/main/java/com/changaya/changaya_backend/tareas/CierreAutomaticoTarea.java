package com.changaya.changaya_backend.tareas;

import java.time.LocalDateTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import com.changaya.changaya_backend.servicios.ChangaServicio;

/**
 * RF55: cada cierto tiempo (10 min por defecto) manda los recordatorios de
 * confirmación pendientes y cierra las changas que el cliente no confirmó a
 * tiempo. La lógica está en ChangaServicio; acá solo se dispara.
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
        try {
            int recordatorios = changaServicio.enviarRecordatoriosConfirmacion(ahora);
            int cerradas = changaServicio.confirmarFinalizacionesVencidas(ahora);
            if (recordatorios > 0 || cerradas > 0) {
                log.info("RF55: {} recordatorio(s) de confirmación, {} changa(s) confirmada(s) automáticamente",
                        recordatorios, cerradas);
            }
        } catch (RuntimeException e) {
            // Que un error no frene las próximas ejecuciones.
            log.error("RF55: falló la confirmación automática", e);
        }
    }
}

package com.changaya.changaya_backend.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Activa las tareas programadas (paquete tareas/): confirmación automática
 * (RF55) y, más adelante, expiración de changas (RF54). Se apagan con
 * changaya.tareas.habilitadas=false (por ejemplo, en los tests).
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(name = "changaya.tareas.habilitadas", havingValue = "true", matchIfMissing = true)
public class TareasProgramadasConfig {
}

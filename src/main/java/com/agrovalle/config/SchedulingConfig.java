package com.agrovalle.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Activa las tareas programadas (@Scheduled). Se puede apagar con
 * agrovalle.pedidos.job-habilitado=false (los tests lo apagan para que el job
 * de vencimiento no corra solo contra la base de pruebas).
 */
@Configuration
@EnableScheduling
@ConditionalOnProperty(
    name = "agrovalle.pedidos.job-habilitado", havingValue = "true", matchIfMissing = true)
public class SchedulingConfig {

}

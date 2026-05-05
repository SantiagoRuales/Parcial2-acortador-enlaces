package com.parcial.acortador.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

/**
 * Configuración del pool de hilos para las operaciones asíncronas (@Async).
 */
@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean(name = "taskExecutor")
    public Executor taskExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(4);          // Hilos mínimos activos
        executor.setMaxPoolSize(10);          // Máximo de hilos simultáneos
        executor.setQueueCapacity(50);        // Cola de tareas pendientes
        executor.setThreadNamePrefix("AcortadorAsync-");
        executor.setKeepAliveSeconds(60);
        executor.initialize();
        return executor;
    }
}

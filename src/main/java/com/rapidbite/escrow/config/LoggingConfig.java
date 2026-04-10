package com.rapidbite.escrow.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;

import jakarta.annotation.PostConstruct;

@Slf4j
@Configuration
public class LoggingConfig {

    @PostConstruct
    public void init() {
        log.info("Logging configuration initialized for Escrow Service");
    }
}

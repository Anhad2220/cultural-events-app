package com.creativeevents.app;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;

@SpringBootApplication
public class CulturalEventsApplication {

    private static final Logger logger = LoggerFactory.getLogger(CulturalEventsApplication.class);

    public static void main(String[] args) {
        logger.info("Starting Cultural Events Management System...");
        SpringApplication.run(CulturalEventsApplication.class, args);
        logger.info("Application started successfully!");
    }
}
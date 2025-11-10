package com.bitcoin.prediction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Bitcoin AI Price Prediction System - Main Application
 * 
 * An enterprise-grade system for predicting Bitcoin prices using:
 * - LSTM neural networks
 * - Prophet time series forecasting
 * - Technical analysis indicators
 * - Real-time data fetching from cryptocurrency exchanges
 * 
 * @author AI Software Architect
 * @version 1.0.0
 */
@SpringBootApplication
@EnableCaching
@EnableScheduling
@EnableAsync
@EnableJpaRepositories
public class BitcoinPredictionApplication {

    public static void main(String[] args) {
        SpringApplication.run(BitcoinPredictionApplication.class, args);
    }
}


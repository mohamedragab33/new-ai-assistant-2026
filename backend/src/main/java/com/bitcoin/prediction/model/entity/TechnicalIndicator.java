package com.bitcoin.prediction.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "technical_indicators",
       uniqueConstraints = @UniqueConstraint(columnNames = {"timestamp", "symbol"}),
       indexes = {
           @Index(name = "idx_indicator_timestamp", columnList = "timestamp DESC"),
           @Index(name = "idx_indicator_symbol", columnList = "symbol"),
           @Index(name = "idx_indicator_created_at", columnList = "created_at DESC")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TechnicalIndicator {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(length = 20, nullable = false)
    private String symbol = "BTCUSDT";

    // RSI (Relative Strength Index)
    @Column(name = "rsi_14", precision = 10, scale = 4)
    private BigDecimal rsi14;

    @Column(name = "rsi_7", precision = 10, scale = 4)
    private BigDecimal rsi7;

    // MACD (Moving Average Convergence Divergence)
    @Column(precision = 10, scale = 4)
    private BigDecimal macd;

    @Column(name = "macd_signal", precision = 10, scale = 4)
    private BigDecimal macdSignal;

    @Column(name = "macd_histogram", precision = 10, scale = 4)
    private BigDecimal macdHistogram;

    // Bollinger Bands
    @Column(name = "bb_upper", precision = 18, scale = 8)
    private BigDecimal bbUpper;

    @Column(name = "bb_middle", precision = 18, scale = 8)
    private BigDecimal bbMiddle;

    @Column(name = "bb_lower", precision = 18, scale = 8)
    private BigDecimal bbLower;

    @Column(name = "bb_width", precision = 10, scale = 4)
    private BigDecimal bbWidth;

    // Moving Averages
    @Column(name = "sma_20", precision = 18, scale = 8)
    private BigDecimal sma20;

    @Column(name = "sma_50", precision = 18, scale = 8)
    private BigDecimal sma50;

    @Column(name = "sma_200", precision = 18, scale = 8)
    private BigDecimal sma200;

    @Column(name = "ema_12", precision = 18, scale = 8)
    private BigDecimal ema12;

    @Column(name = "ema_26", precision = 18, scale = 8)
    private BigDecimal ema26;

    @Column(name = "ema_50", precision = 18, scale = 8)
    private BigDecimal ema50;

    // Volume Indicators
    @Column(name = "volume_ma_20", precision = 18, scale = 8)
    private BigDecimal volumeMa20;

    @Column(name = "volume_ratio", precision = 10, scale = 4)
    private BigDecimal volumeRatio;

    // ATR (Average True Range)
    @Column(name = "atr_14", precision = 18, scale = 8)
    private BigDecimal atr14;

    // Stochastic Oscillator
    @Column(name = "stoch_k", precision = 10, scale = 4)
    private BigDecimal stochK;

    @Column(name = "stoch_d", precision = 10, scale = 4)
    private BigDecimal stochD;

    // OBV (On Balance Volume)
    @Column(precision = 18, scale = 2)
    private BigDecimal obv;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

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
@Table(name = "price_data", 
       uniqueConstraints = @UniqueConstraint(columnNames = {"timestamp", "source", "symbol"}),
       indexes = {
           @Index(name = "idx_price_timestamp", columnList = "timestamp DESC"),
           @Index(name = "idx_price_symbol", columnList = "symbol"),
           @Index(name = "idx_price_created_at", columnList = "created_at DESC")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PriceData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime timestamp;

    @Column(name = "open_price", nullable = false, precision = 18, scale = 8)
    private BigDecimal openPrice;

    @Column(name = "high_price", nullable = false, precision = 18, scale = 8)
    private BigDecimal highPrice;

    @Column(name = "low_price", nullable = false, precision = 18, scale = 8)
    private BigDecimal lowPrice;

    @Column(name = "close_price", nullable = false, precision = 18, scale = 8)
    private BigDecimal closePrice;

    @Column(precision = 18, scale = 8)
    private BigDecimal volume;

    @Column(length = 50, nullable = false)
    private String source = "binance";

    @Column(length = 20, nullable = false)
    private String symbol = "BTCUSDT";

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

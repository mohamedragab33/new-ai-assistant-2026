package com.bitcoin.prediction.model.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

@Entity
@Table(name = "predictions",
       indexes = {
           @Index(name = "idx_prediction_timestamp", columnList = "prediction_timestamp DESC"),
           @Index(name = "idx_prediction_target_timestamp", columnList = "target_timestamp DESC"),
           @Index(name = "idx_prediction_model", columnList = "model_name, model_version"),
           @Index(name = "idx_prediction_status", columnList = "status"),
           @Index(name = "idx_prediction_created_at", columnList = "created_at DESC")
       })
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Prediction {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "prediction_timestamp", nullable = false)
    private LocalDateTime predictionTimestamp;

    @Column(name = "target_timestamp", nullable = false)
    private LocalDateTime targetTimestamp;

    @Column(name = "predicted_price", nullable = false, precision = 18, scale = 8)
    private BigDecimal predictedPrice;

    @Column(name = "confidence_score", precision = 5, scale = 4)
    private BigDecimal confidenceScore;

    @Column(name = "model_name", nullable = false, length = 50)
    private String modelName;

    @Column(name = "model_version", nullable = false, length = 50)
    private String modelVersion;

    @Column(name = "prediction_horizon", nullable = false, length = 20)
    private String predictionHorizon;

    @Column(name = "actual_price", precision = 18, scale = 8)
    private BigDecimal actualPrice;

    @Column(name = "prediction_error", precision = 18, scale = 8)
    private BigDecimal predictionError;

    @Column(name = "direction_correct")
    private Boolean directionCorrect;

    @Column(length = 20)
    private String status = "pending";

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> metadata;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
}

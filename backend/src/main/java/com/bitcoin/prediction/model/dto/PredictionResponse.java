package com.bitcoin.prediction.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PredictionResponse {
    private Long id;
    private LocalDateTime predictionTimestamp;
    private LocalDateTime targetTimestamp;
    private BigDecimal predictedPrice;
    private BigDecimal confidenceScore;
    private String modelName;
    private String modelVersion;
    private String predictionHorizon;
    private BigDecimal actualPrice;
    private BigDecimal predictionError;
    private Boolean directionCorrect;
    private String status;
}

package com.bitcoin.prediction.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PredictionRequest {
    private String horizon = "1h";
    private String symbol = "BTCUSDT";
}

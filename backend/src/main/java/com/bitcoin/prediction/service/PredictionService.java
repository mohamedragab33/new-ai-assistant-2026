package com.bitcoin.prediction.service;

import com.bitcoin.prediction.model.dto.PredictionResponse;
import com.bitcoin.prediction.model.entity.Prediction;
import com.bitcoin.prediction.model.entity.PriceData;
import com.bitcoin.prediction.model.entity.TechnicalIndicator;
import com.bitcoin.prediction.repository.PredictionRepository;
import com.bitcoin.prediction.repository.PriceDataRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class PredictionService {

    @Value("${api.python.url}")
    private String pythonApiUrl;

    private final PredictionRepository predictionRepository;
    private final PriceDataRepository priceDataRepository;
    private final TechnicalAnalysisService technicalAnalysisService;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public PredictionResponse getPrediction(String symbol, String horizon) {
        log.info("Generating prediction for {} with horizon {}", symbol, horizon);
        
        try {
            // Fetch recent price data
            List<PriceData> recentData = priceDataRepository.findTop60BySymbolOrderByTimestampDesc(symbol);
            if (recentData.isEmpty()) {
                throw new RuntimeException("No price data available");
            }

            // Calculate indicators
            TechnicalIndicator indicators = technicalAnalysisService.calculateAllIndicators(symbol);

            // Prepare features for Python API
            Map<String, Object> requestBody = prepareFeaturesForPrediction(recentData, indicators);
            
            // Call Python prediction API
            String url = pythonApiUrl + "/predict";
            ResponseEntity<Map> response = restTemplate.postForEntity(url, requestBody, Map.class);
            
            if (response.getBody() != null) {
                Prediction prediction = mapToPrediction(response.getBody(), horizon, symbol);
                predictionRepository.save(prediction);
                
                return buildPredictionResponse(prediction);
            }
            
            throw new RuntimeException("No response from Python API");
        } catch (Exception e) {
            log.error("Prediction failed", e);
            throw new RuntimeException("Failed to generate prediction", e);
        }
    }

    private Map<String, Object> prepareFeaturesForPrediction(List<PriceData> priceData, TechnicalIndicator indicators) {
        List<List<Double>> features = priceData.stream()
                .map(pd -> Arrays.asList(
                        pd.getClosePrice().doubleValue(),
                        pd.getVolume().doubleValue(),
                        indicators != null && indicators.getRsi14() != null ? indicators.getRsi14().doubleValue() : 50.0,
                        indicators != null && indicators.getMacd() != null ? indicators.getMacd().doubleValue() : 0.0
                ))
                .collect(Collectors.toList());

        Map<String, Object> requestBody = new HashMap<>();
        requestBody.put("features", features);
        requestBody.put("timestamp", LocalDateTime.now().toString());
        return requestBody;
    }

    private Prediction mapToPrediction(Map<String, Object> pythonResponse, String horizon, String symbol) {
        Prediction prediction = new Prediction();
        prediction.setPredictionTimestamp(LocalDateTime.now());
        prediction.setTargetTimestamp(calculateTargetTimestamp(horizon));
        prediction.setPredictedPrice(new BigDecimal(pythonResponse.get("predicted_price").toString()));
        prediction.setConfidenceScore(new BigDecimal(pythonResponse.getOrDefault("confidence_score", 0.7).toString()));
        prediction.setModelName("lstm");
        prediction.setModelVersion("v1.0.0");
        prediction.setPredictionHorizon(horizon);
        prediction.setStatus("pending");
        return prediction;
    }

    private LocalDateTime calculateTargetTimestamp(String horizon) {
        return switch (horizon) {
            case "1h" -> LocalDateTime.now().plusHours(1);
            case "4h" -> LocalDateTime.now().plusHours(4);
            case "24h" -> LocalDateTime.now().plusHours(24);
            default -> LocalDateTime.now().plusHours(1);
        };
    }

    private PredictionResponse buildPredictionResponse(Prediction prediction) {
        return PredictionResponse.builder()
                .id(prediction.getId())
                .predictionTimestamp(prediction.getPredictionTimestamp())
                .targetTimestamp(prediction.getTargetTimestamp())
                .predictedPrice(prediction.getPredictedPrice())
                .confidenceScore(prediction.getConfidenceScore())
                .modelName(prediction.getModelName())
                .modelVersion(prediction.getModelVersion())
                .predictionHorizon(prediction.getPredictionHorizon())
                .status(prediction.getStatus())
                .build();
    }
}

package com.bitcoin.prediction.controller;

import com.bitcoin.prediction.model.dto.PredictionRequest;
import com.bitcoin.prediction.model.dto.PredictionResponse;
import com.bitcoin.prediction.service.PredictionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/predictions")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class PredictionController {

    private final PredictionService predictionService;

    @PostMapping("/generate")
    public ResponseEntity<PredictionResponse> generatePrediction(@RequestBody PredictionRequest request) {
        log.info("Received prediction request for symbol: {}, horizon: {}", request.getSymbol(), request.getHorizon());
        PredictionResponse response = predictionService.getPrediction(request.getSymbol(), request.getHorizon());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/latest")
    public ResponseEntity<PredictionResponse> getLatestPrediction(
            @RequestParam(defaultValue = "BTCUSDT") String symbol,
            @RequestParam(defaultValue = "1h") String horizon) {
        log.info("Fetching latest prediction");
        PredictionResponse response = predictionService.getPrediction(symbol, horizon);
        return ResponseEntity.ok(response);
    }
}

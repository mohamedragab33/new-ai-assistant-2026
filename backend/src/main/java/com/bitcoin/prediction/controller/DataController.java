package com.bitcoin.prediction.controller;

import com.bitcoin.prediction.model.dto.PriceDataResponse;
import com.bitcoin.prediction.model.entity.PriceData;
import com.bitcoin.prediction.repository.PriceDataRepository;
import com.bitcoin.prediction.service.DataFetcherService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/data")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DataController {

    private final DataFetcherService dataFetcherService;
    private final PriceDataRepository priceDataRepository;

    @GetMapping("/latest")
    public ResponseEntity<PriceDataResponse> getLatestPrice(
            @RequestParam(defaultValue = "BTCUSDT") String symbol) {
        log.info("Fetching latest price for {}", symbol);
        PriceData priceData = dataFetcherService.fetchLatestPrice(symbol);
        return ResponseEntity.ok(mapToResponse(priceData));
    }

    @GetMapping("/historical")
    public ResponseEntity<List<PriceDataResponse>> getHistoricalData(
            @RequestParam(defaultValue = "BTCUSDT") String symbol,
            @RequestParam(defaultValue = "1h") String interval,
            @RequestParam(defaultValue = "100") int limit) {
        log.info("Fetching historical data");
        List<PriceData> data = dataFetcherService.fetchHistoricalData(symbol, interval, limit);
        return ResponseEntity.ok(data.stream().map(this::mapToResponse).collect(Collectors.toList()));
    }

    private PriceDataResponse mapToResponse(PriceData priceData) {
        return PriceDataResponse.builder()
                .id(priceData.getId())
                .timestamp(priceData.getTimestamp())
                .openPrice(priceData.getOpenPrice())
                .highPrice(priceData.getHighPrice())
                .lowPrice(priceData.getLowPrice())
                .closePrice(priceData.getClosePrice())
                .volume(priceData.getVolume())
                .source(priceData.getSource())
                .symbol(priceData.getSymbol())
                .build();
    }
}

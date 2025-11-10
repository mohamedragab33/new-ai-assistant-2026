package com.bitcoin.prediction.service;

import com.bitcoin.prediction.model.entity.PriceData;
import com.bitcoin.prediction.repository.PriceDataRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class DataFetcherService {

    private static final String BINANCE_API = "https://api.binance.com/api/v3/klines";
    private final PriceDataRepository priceDataRepository;
    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    @Value("${api.binance.api-key:}")
    private String binanceApiKey;

    @CacheEvict(value = "priceData", allEntries = true)
    public List<PriceData> fetchHistoricalData(String symbol, String interval, int limit) {
        log.info("Fetching historical data for {} with interval {} and limit {}", symbol, interval, limit);
        
        try {
            String url = String.format("%s?symbol=%s&interval=%s&limit=%d", 
                    BINANCE_API, symbol, interval, limit);
            
            String response = restTemplate.getForObject(url, String.class);
            JsonNode data = objectMapper.readTree(response);
            
            List<PriceData> priceDataList = new ArrayList<>();
            for (JsonNode candle : data) {
                PriceData priceData = mapToPriceData(candle, symbol);
                priceDataList.add(priceData);
            }
            
            priceDataRepository.saveAll(priceDataList);
            log.info("Successfully fetched and saved {} price data records", priceDataList.size());
            
            return priceDataList;
        } catch (Exception e) {
            log.error("Error fetching historical data", e);
            throw new RuntimeException("Failed to fetch historical data", e);
        }
    }

    @CacheEvict(value = "priceData", allEntries = true)
    public PriceData fetchLatestPrice(String symbol) {
        log.info("Fetching latest price for {}", symbol);
        
        try {
            String url = String.format("%s?symbol=%s&interval=1h&limit=1", BINANCE_API, symbol);
            String response = restTemplate.getForObject(url, String.class);
            JsonNode data = objectMapper.readTree(response);
            
            if (data.isArray() && data.size() > 0) {
                PriceData priceData = mapToPriceData(data.get(0), symbol);
                priceDataRepository.save(priceData);
                log.info("Successfully fetched latest price: {}", priceData.getClosePrice());
                return priceData;
            }
            
            throw new RuntimeException("No price data returned");
        } catch (Exception e) {
            log.error("Error fetching latest price", e);
            throw new RuntimeException("Failed to fetch latest price", e);
        }
    }

    private PriceData mapToPriceData(JsonNode data, String symbol) {
        PriceData priceData = new PriceData();
        priceData.setTimestamp(LocalDateTime.ofInstant(
                Instant.ofEpochMilli(data.get(0).asLong()), ZoneOffset.UTC));
        priceData.setOpenPrice(new BigDecimal(data.get(1).asText()));
        priceData.setHighPrice(new BigDecimal(data.get(2).asText()));
        priceData.setLowPrice(new BigDecimal(data.get(3).asText()));
        priceData.setClosePrice(new BigDecimal(data.get(4).asText()));
        priceData.setVolume(new BigDecimal(data.get(5).asText()));
        priceData.setSymbol(symbol);
        priceData.setSource("binance");
        return priceData;
    }
}

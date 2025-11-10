package com.bitcoin.prediction.service;

import com.bitcoin.prediction.model.entity.PriceData;
import com.bitcoin.prediction.model.entity.TechnicalIndicator;
import com.bitcoin.prediction.repository.PriceDataRepository;
import com.bitcoin.prediction.repository.TechnicalIndicatorRepository;
import com.bitcoin.prediction.util.IndicatorCalculator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class TechnicalAnalysisService {

    private final PriceDataRepository priceDataRepository;
    private final TechnicalIndicatorRepository indicatorRepository;
    private final IndicatorCalculator indicatorCalculator;

    @Cacheable(value = "indicators", key = "#symbol")
    public TechnicalIndicator calculateAllIndicators(String symbol) {
        log.info("Calculating all technical indicators for {}", symbol);
        
        List<PriceData> recentData = priceDataRepository.findTop200BySymbolOrderByTimestampDesc(symbol);
        if (recentData.isEmpty()) {
            log.warn("No price data available for indicators calculation");
            return null;
        }

        List<BigDecimal> closePrices = recentData.stream()
                .map(PriceData::getClosePrice)
                .collect(Collectors.toList());

        TechnicalIndicator indicator = new TechnicalIndicator();
        indicator.setTimestamp(LocalDateTime.now());
        indicator.setSymbol(symbol);

        // Calculate RSI
        indicator.setRsi14(indicatorCalculator.calculateRSI(closePrices, 14));
        indicator.setRsi7(indicatorCalculator.calculateRSI(closePrices, 7));

        // Calculate MACD
        Map<String, BigDecimal> macd = indicatorCalculator.calculateMACD(closePrices);
        indicator.setMacd(macd.get("macd"));
        indicator.setMacdSignal(macd.get("signal"));
        indicator.setMacdHistogram(macd.get("histogram"));

        // Calculate Bollinger Bands
        Map<String, BigDecimal> bb = indicatorCalculator.calculateBollingerBands(closePrices, 20);
        indicator.setBbUpper(bb.get("upper"));
        indicator.setBbMiddle(bb.get("middle"));
        indicator.setBbLower(bb.get("lower"));

        // Calculate Moving Averages
        indicator.setSma20(indicatorCalculator.calculateSMA(closePrices, 20));
        indicator.setSma50(indicatorCalculator.calculateSMA(closePrices, 50));
        indicator.setSma200(indicatorCalculator.calculateSMA(closePrices, 200));
        indicator.setEma12(indicatorCalculator.calculateEMA(closePrices, 12));
        indicator.setEma26(indicatorCalculator.calculateEMA(closePrices, 26));
        indicator.setEma50(indicatorCalculator.calculateEMA(closePrices, 50));

        indicatorRepository.save(indicator);
        log.info("Technical indicators calculated and saved successfully");
        
        return indicator;
    }

    public TechnicalIndicator getLatestIndicators(String symbol) {
        return indicatorRepository.findFirstBySymbolOrderByTimestampDesc(symbol)
                .orElse(null);
    }
}

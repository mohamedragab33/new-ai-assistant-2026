package com.bitcoin.prediction.util;

import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class IndicatorCalculator {

    public BigDecimal calculateRSI(List<BigDecimal> prices, int period) {
        if (prices.size() < period + 1) {
            return BigDecimal.ZERO;
        }

        List<BigDecimal> gains = new ArrayList<>();
        List<BigDecimal> losses = new ArrayList<>();

        for (int i = 1; i < prices.size(); i++) {
            BigDecimal change = prices.get(i).subtract(prices.get(i - 1));
            gains.add(change.compareTo(BigDecimal.ZERO) > 0 ? change : BigDecimal.ZERO);
            losses.add(change.compareTo(BigDecimal.ZERO) < 0 ? change.abs() : BigDecimal.ZERO);
        }

        BigDecimal avgGain = gains.stream().limit(period)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);

        BigDecimal avgLoss = losses.stream().limit(period)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .divide(BigDecimal.valueOf(period), 4, RoundingMode.HALF_UP);

        if (avgLoss.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.valueOf(100);
        }

        BigDecimal rs = avgGain.divide(avgLoss, 4, RoundingMode.HALF_UP);
        return BigDecimal.valueOf(100).subtract(
                BigDecimal.valueOf(100).divide(BigDecimal.ONE.add(rs), 4, RoundingMode.HALF_UP)
        );
    }

    public Map<String, BigDecimal> calculateMACD(List<BigDecimal> prices) {
        BigDecimal ema12 = calculateEMA(prices, 12);
        BigDecimal ema26 = calculateEMA(prices, 26);
        BigDecimal macd = ema12.subtract(ema26);
        // Simplified signal calculation
        BigDecimal signal = macd.multiply(BigDecimal.valueOf(0.9));
        BigDecimal histogram = macd.subtract(signal);

        return Map.of(
                "macd", macd,
                "signal", signal,
                "histogram", histogram
        );
    }

    public Map<String, BigDecimal> calculateBollingerBands(List<BigDecimal> prices, int period) {
        BigDecimal sma = calculateSMA(prices, period);
        BigDecimal stdDev = calculateStdDev(prices, period, sma);

        return Map.of(
                "upper", sma.add(stdDev.multiply(BigDecimal.valueOf(2))),
                "middle", sma,
                "lower", sma.subtract(stdDev.multiply(BigDecimal.valueOf(2)))
        );
    }

    public BigDecimal calculateEMA(List<BigDecimal> prices, int period) {
        if (prices.isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal multiplier = BigDecimal.valueOf(2.0).divide(
                BigDecimal.valueOf(period + 1), 10, RoundingMode.HALF_UP
        );

        BigDecimal ema = prices.get(0);
        for (int i = 1; i < Math.min(prices.size(), period * 2); i++) {
            ema = prices.get(i).subtract(ema).multiply(multiplier).add(ema);
        }

        return ema.setScale(8, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateSMA(List<BigDecimal> prices, int period) {
        if (prices.size() < period) {
            period = prices.size();
        }

        BigDecimal sum = prices.stream()
                .limit(period)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return sum.divide(BigDecimal.valueOf(period), 8, RoundingMode.HALF_UP);
    }

    private BigDecimal calculateStdDev(List<BigDecimal> prices, int period, BigDecimal mean) {
        if (prices.size() < period) {
            period = prices.size();
        }

        BigDecimal variance = BigDecimal.ZERO;
        for (int i = 0; i < period; i++) {
            BigDecimal diff = prices.get(i).subtract(mean);
            variance = variance.add(diff.multiply(diff));
        }

        variance = variance.divide(BigDecimal.valueOf(period), 10, RoundingMode.HALF_UP);

        return BigDecimal.valueOf(Math.sqrt(variance.doubleValue()))
                .setScale(8, RoundingMode.HALF_UP);
    }
}

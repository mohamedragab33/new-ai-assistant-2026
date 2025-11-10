-- Bitcoin AI Prediction System - Database Schema
-- Tables for storing price data, predictions, and technical indicators

-- ============================================================================
-- PRICE DATA TABLE
-- ============================================================================
CREATE TABLE IF NOT EXISTS price_data (
    id BIGSERIAL PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    open_price DECIMAL(18, 8) NOT NULL,
    high_price DECIMAL(18, 8) NOT NULL,
    low_price DECIMAL(18, 8) NOT NULL,
    close_price DECIMAL(18, 8) NOT NULL,
    volume DECIMAL(18, 8),
    source VARCHAR(50) NOT NULL DEFAULT 'binance',
    symbol VARCHAR(20) NOT NULL DEFAULT 'BTCUSDT',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT unique_price_timestamp_source UNIQUE(timestamp, source, symbol)
);

CREATE INDEX idx_price_timestamp ON price_data(timestamp DESC);
CREATE INDEX idx_price_symbol ON price_data(symbol);
CREATE INDEX idx_price_created_at ON price_data(created_at DESC);

COMMENT ON TABLE price_data IS 'Stores historical and real-time Bitcoin price data';
COMMENT ON COLUMN price_data.timestamp IS 'Price data timestamp (UTC)';
COMMENT ON COLUMN price_data.source IS 'Data source (binance, coinbase, etc.)';

-- ============================================================================
-- PREDICTIONS TABLE
-- ============================================================================
CREATE TABLE IF NOT EXISTS predictions (
    id BIGSERIAL PRIMARY KEY,
    prediction_timestamp TIMESTAMP NOT NULL,
    target_timestamp TIMESTAMP NOT NULL,
    predicted_price DECIMAL(18, 8) NOT NULL,
    confidence_score DECIMAL(5, 4),
    model_name VARCHAR(50) NOT NULL,
    model_version VARCHAR(50) NOT NULL,
    prediction_horizon VARCHAR(20) NOT NULL,
    actual_price DECIMAL(18, 8),
    prediction_error DECIMAL(18, 8),
    direction_correct BOOLEAN,
    status VARCHAR(20) DEFAULT 'pending',
    metadata JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_prediction_timestamp ON predictions(prediction_timestamp DESC);
CREATE INDEX idx_prediction_target_timestamp ON predictions(target_timestamp DESC);
CREATE INDEX idx_prediction_model ON predictions(model_name, model_version);
CREATE INDEX idx_prediction_status ON predictions(status);
CREATE INDEX idx_prediction_created_at ON predictions(created_at DESC);

COMMENT ON TABLE predictions IS 'Stores price predictions from ML models';
COMMENT ON COLUMN predictions.prediction_timestamp IS 'When the prediction was made';
COMMENT ON COLUMN predictions.target_timestamp IS 'Time for which the prediction is made';
COMMENT ON COLUMN predictions.confidence_score IS 'Model confidence (0-1)';
COMMENT ON COLUMN predictions.direction_correct IS 'Whether price direction was predicted correctly';

-- ============================================================================
-- TECHNICAL INDICATORS TABLE
-- ============================================================================
CREATE TABLE IF NOT EXISTS technical_indicators (
    id BIGSERIAL PRIMARY KEY,
    timestamp TIMESTAMP NOT NULL,
    symbol VARCHAR(20) NOT NULL DEFAULT 'BTCUSDT',
    
    -- RSI (Relative Strength Index)
    rsi_14 DECIMAL(10, 4),
    rsi_7 DECIMAL(10, 4),
    
    -- MACD (Moving Average Convergence Divergence)
    macd DECIMAL(10, 4),
    macd_signal DECIMAL(10, 4),
    macd_histogram DECIMAL(10, 4),
    
    -- Bollinger Bands
    bb_upper DECIMAL(18, 8),
    bb_middle DECIMAL(18, 8),
    bb_lower DECIMAL(18, 8),
    bb_width DECIMAL(10, 4),
    
    -- Moving Averages
    sma_20 DECIMAL(18, 8),
    sma_50 DECIMAL(18, 8),
    sma_200 DECIMAL(18, 8),
    ema_12 DECIMAL(18, 8),
    ema_26 DECIMAL(18, 8),
    ema_50 DECIMAL(18, 8),
    
    -- Volume Indicators
    volume_ma_20 DECIMAL(18, 8),
    volume_ratio DECIMAL(10, 4),
    
    -- ATR (Average True Range)
    atr_14 DECIMAL(18, 8),
    
    -- Stochastic Oscillator
    stoch_k DECIMAL(10, 4),
    stoch_d DECIMAL(10, 4),
    
    -- Additional Indicators
    obv DECIMAL(18, 2),
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT unique_indicator_timestamp_symbol UNIQUE(timestamp, symbol)
);

CREATE INDEX idx_indicator_timestamp ON technical_indicators(timestamp DESC);
CREATE INDEX idx_indicator_symbol ON technical_indicators(symbol);
CREATE INDEX idx_indicator_created_at ON technical_indicators(created_at DESC);

COMMENT ON TABLE technical_indicators IS 'Stores calculated technical indicators';
COMMENT ON COLUMN technical_indicators.rsi_14 IS 'Relative Strength Index (14-period)';
COMMENT ON COLUMN technical_indicators.macd IS 'MACD line value';
COMMENT ON COLUMN technical_indicators.bb_upper IS 'Bollinger Band upper line';

-- ============================================================================
-- MODEL PERFORMANCE TABLE
-- ============================================================================
CREATE TABLE IF NOT EXISTS model_performance (
    id BIGSERIAL PRIMARY KEY,
    model_name VARCHAR(50) NOT NULL,
    model_version VARCHAR(50) NOT NULL,
    evaluation_date TIMESTAMP NOT NULL,
    
    -- Accuracy Metrics
    mae DECIMAL(18, 8),
    rmse DECIMAL(18, 8),
    mape DECIMAL(10, 4),
    r2_score DECIMAL(10, 4),
    direction_accuracy DECIMAL(5, 4),
    
    -- Performance by Horizon
    mae_1h DECIMAL(18, 8),
    mae_24h DECIMAL(18, 8),
    mae_7d DECIMAL(18, 8),
    
    -- Training Info
    training_samples INTEGER,
    test_samples INTEGER,
    training_duration_seconds INTEGER,
    
    -- Additional Metadata
    hyperparameters JSONB,
    notes TEXT,
    
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT unique_model_evaluation UNIQUE(model_name, model_version, evaluation_date)
);

CREATE INDEX idx_model_performance_date ON model_performance(evaluation_date DESC);
CREATE INDEX idx_model_performance_model ON model_performance(model_name, model_version);

COMMENT ON TABLE model_performance IS 'Tracks ML model performance metrics over time';

-- ============================================================================
-- SYSTEM LOGS TABLE
-- ============================================================================
CREATE TABLE IF NOT EXISTS system_logs (
    id BIGSERIAL PRIMARY KEY,
    log_level VARCHAR(20) NOT NULL,
    component VARCHAR(100) NOT NULL,
    message TEXT NOT NULL,
    details JSONB,
    error_trace TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_system_logs_level ON system_logs(log_level);
CREATE INDEX idx_system_logs_component ON system_logs(component);
CREATE INDEX idx_system_logs_created_at ON system_logs(created_at DESC);

COMMENT ON TABLE system_logs IS 'Application and system logs';

-- ============================================================================
-- DATA QUALITY TABLE
-- ============================================================================
CREATE TABLE IF NOT EXISTS data_quality_checks (
    id BIGSERIAL PRIMARY KEY,
    check_timestamp TIMESTAMP NOT NULL,
    table_name VARCHAR(100) NOT NULL,
    check_type VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    records_checked INTEGER,
    issues_found INTEGER,
    issue_details JSONB,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_data_quality_timestamp ON data_quality_checks(check_timestamp DESC);
CREATE INDEX idx_data_quality_table ON data_quality_checks(table_name);

COMMENT ON TABLE data_quality_checks IS 'Data quality validation results';

-- ============================================================================
-- VIEWS
-- ============================================================================

-- Latest predictions with actual prices
CREATE OR REPLACE VIEW v_prediction_accuracy AS
SELECT 
    p.id,
    p.prediction_timestamp,
    p.target_timestamp,
    p.predicted_price,
    p.actual_price,
    p.prediction_error,
    p.confidence_score,
    p.model_name,
    p.model_version,
    p.prediction_horizon,
    p.direction_correct,
    ABS(p.prediction_error) / NULLIF(p.actual_price, 0) * 100 AS mape,
    CASE 
        WHEN p.actual_price IS NOT NULL THEN 'completed'
        WHEN p.target_timestamp < NOW() THEN 'pending_actual'
        ELSE 'future'
    END AS evaluation_status
FROM predictions p
WHERE p.target_timestamp >= NOW() - INTERVAL '30 days'
ORDER BY p.prediction_timestamp DESC;

COMMENT ON VIEW v_prediction_accuracy IS 'Prediction accuracy analysis with calculated metrics';

-- Latest price data with indicators
CREATE OR REPLACE VIEW v_latest_market_data AS
SELECT 
    pd.timestamp,
    pd.close_price,
    pd.volume,
    ti.rsi_14,
    ti.macd,
    ti.macd_signal,
    ti.bb_upper,
    ti.bb_middle,
    ti.bb_lower,
    ti.sma_50,
    ti.sma_200
FROM price_data pd
LEFT JOIN technical_indicators ti ON pd.timestamp = ti.timestamp AND pd.symbol = ti.symbol
WHERE pd.timestamp >= NOW() - INTERVAL '7 days'
ORDER BY pd.timestamp DESC;

COMMENT ON VIEW v_latest_market_data IS 'Combined price and indicator data for last 7 days';

-- Model performance summary
CREATE OR REPLACE VIEW v_model_performance_summary AS
SELECT 
    model_name,
    model_version,
    AVG(mae) AS avg_mae,
    AVG(rmse) AS avg_rmse,
    AVG(direction_accuracy) AS avg_direction_accuracy,
    MAX(evaluation_date) AS last_evaluation,
    COUNT(*) AS evaluation_count
FROM model_performance
GROUP BY model_name, model_version
ORDER BY last_evaluation DESC;

COMMENT ON VIEW v_model_performance_summary IS 'Aggregated model performance metrics';

-- ============================================================================
-- FUNCTIONS
-- ============================================================================

-- Function to update prediction with actual price
CREATE OR REPLACE FUNCTION update_prediction_with_actual()
RETURNS TRIGGER AS $$
BEGIN
    UPDATE predictions
    SET 
        actual_price = NEW.close_price,
        prediction_error = predicted_price - NEW.close_price,
        direction_correct = CASE 
            WHEN LAG(close_price) OVER (ORDER BY timestamp) IS NULL THEN NULL
            WHEN (predicted_price > LAG(close_price) OVER (ORDER BY timestamp) AND 
                  NEW.close_price > LAG(close_price) OVER (ORDER BY timestamp)) THEN TRUE
            WHEN (predicted_price < LAG(close_price) OVER (ORDER BY timestamp) AND 
                  NEW.close_price < LAG(close_price) OVER (ORDER BY timestamp)) THEN TRUE
            ELSE FALSE
        END,
        status = 'completed',
        updated_at = CURRENT_TIMESTAMP
    WHERE target_timestamp = NEW.timestamp
    AND actual_price IS NULL;
    
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Function to clean old data
CREATE OR REPLACE FUNCTION clean_old_data(days_to_keep INTEGER DEFAULT 90)
RETURNS INTEGER AS $$
DECLARE
    deleted_count INTEGER;
BEGIN
    WITH deleted AS (
        DELETE FROM price_data
        WHERE created_at < NOW() - INTERVAL '1 day' * days_to_keep
        RETURNING *
    )
    SELECT COUNT(*) INTO deleted_count FROM deleted;
    
    RETURN deleted_count;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION clean_old_data IS 'Removes data older than specified days';

-- Function to calculate prediction accuracy
CREATE OR REPLACE FUNCTION calculate_prediction_accuracy(
    model_name_param VARCHAR,
    days_back INTEGER DEFAULT 7
)
RETURNS TABLE (
    total_predictions BIGINT,
    completed_predictions BIGINT,
    avg_mae NUMERIC,
    avg_mape NUMERIC,
    direction_accuracy NUMERIC
) AS $$
BEGIN
    RETURN QUERY
    SELECT 
        COUNT(*)::BIGINT AS total_predictions,
        COUNT(actual_price)::BIGINT AS completed_predictions,
        AVG(ABS(prediction_error))::NUMERIC AS avg_mae,
        AVG(ABS(prediction_error) / NULLIF(actual_price, 0) * 100)::NUMERIC AS avg_mape,
        (COUNT(CASE WHEN direction_correct = TRUE THEN 1 END)::NUMERIC / 
         NULLIF(COUNT(direction_correct), 0) * 100)::NUMERIC AS direction_accuracy
    FROM predictions
    WHERE model_name = model_name_param
    AND prediction_timestamp >= NOW() - INTERVAL '1 day' * days_back;
END;
$$ LANGUAGE plpgsql;

COMMENT ON FUNCTION calculate_prediction_accuracy IS 'Calculate accuracy metrics for a specific model';

-- ============================================================================
-- TRIGGERS
-- ============================================================================

-- Trigger to auto-update updated_at column
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

CREATE TRIGGER update_price_data_updated_at
    BEFORE UPDATE ON price_data
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_predictions_updated_at
    BEFORE UPDATE ON predictions
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

CREATE TRIGGER update_technical_indicators_updated_at
    BEFORE UPDATE ON technical_indicators
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- INITIAL DATA
-- ============================================================================

-- Insert initial system log
INSERT INTO system_logs (log_level, component, message) 
VALUES ('INFO', 'DATABASE', 'Database schema created successfully');

-- Grant permissions (if needed)
GRANT ALL PRIVILEGES ON ALL TABLES IN SCHEMA public TO bitcoin_user;
GRANT ALL PRIVILEGES ON ALL SEQUENCES IN SCHEMA public TO bitcoin_user;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO bitcoin_user;

-- Log completion
DO $$
BEGIN
    RAISE NOTICE 'Schema creation completed successfully';
    RAISE NOTICE 'Tables created: price_data, predictions, technical_indicators, model_performance, system_logs, data_quality_checks';
    RAISE NOTICE 'Views created: v_prediction_accuracy, v_latest_market_data, v_model_performance_summary';
    RAISE NOTICE 'Functions created: update_prediction_with_actual, clean_old_data, calculate_prediction_accuracy';
END $$;


-- Bitcoin AI Prediction System - Database Initialization
-- This script runs first when the PostgreSQL container starts

-- Create extensions
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";
CREATE EXTENSION IF NOT EXISTS "pg_trgm";

-- Set timezone
SET timezone = 'UTC';

-- Create custom types
CREATE TYPE prediction_horizon AS ENUM ('1h', '4h', '24h', '7d');
CREATE TYPE prediction_status AS ENUM ('pending', 'completed', 'failed');

-- Log database initialization
DO $$
BEGIN
    RAISE NOTICE 'Bitcoin AI Prediction Database initialized successfully';
    RAISE NOTICE 'Timestamp: %', NOW();
END $$;


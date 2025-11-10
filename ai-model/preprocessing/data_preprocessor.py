"""
Data Preprocessing Module for Bitcoin Price Prediction
Handles data loading, cleaning, feature engineering, and scaling
"""
import pandas as pd
import numpy as np
from sklearn.preprocessing import MinMaxScaler
import pickle
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


class DataPreprocessor:
    def __init__(self):
        """Initialize the data preprocessor"""
        self.scaler = MinMaxScaler(feature_range=(0, 1))
        self.feature_names = []
        logger.info("DataPreprocessor initialized")

    def load_data_from_db(self, connection_string):
        """
        Load price data from PostgreSQL database
        
        Args:
            connection_string: Database connection string
            
        Returns:
            DataFrame with price data
        """
        logger.info("Loading data from database...")
        
        query = """
        SELECT timestamp, open_price, high_price, low_price, 
               close_price, volume
        FROM price_data
        WHERE symbol = 'BTCUSDT'
        ORDER BY timestamp ASC
        """
        
        df = pd.read_sql(query, connection_string)
        df['timestamp'] = pd.to_datetime(df['timestamp'])
        df = df.set_index('timestamp')
        
        logger.info(f"Loaded {len(df)} records from database")
        return df

    def add_technical_indicators(self, df):
        """
        Add technical indicators as features
        
        Args:
            df: DataFrame with OHLCV data
            
        Returns:
            DataFrame with added indicators
        """
        logger.info("Calculating technical indicators...")
        
        # RSI
        delta = df['close_price'].diff()
        gain = (delta.where(delta > 0, 0)).rolling(window=14).mean()
        loss = (-delta.where(delta < 0, 0)).rolling(window=14).mean()
        rs = gain / loss
        df['rsi'] = 100 - (100 / (1 + rs))
        
        # MACD
        df['ema_12'] = df['close_price'].ewm(span=12, adjust=False).mean()
        df['ema_26'] = df['close_price'].ewm(span=26, adjust=False).mean()
        df['macd'] = df['ema_12'] - df['ema_26']
        df['macd_signal'] = df['macd'].ewm(span=9, adjust=False).mean()
        
        # Bollinger Bands
        df['sma_20'] = df['close_price'].rolling(window=20).mean()
        df['bb_std'] = df['close_price'].rolling(window=20).std()
        df['bb_upper'] = df['sma_20'] + (df['bb_std'] * 2)
        df['bb_lower'] = df['sma_20'] - (df['bb_std'] * 2)
        
        # Moving Averages
        df['sma_50'] = df['close_price'].rolling(window=50).mean()
        df['sma_200'] = df['close_price'].rolling(window=200).mean()
        
        # Price momentum
        df['momentum'] = df['close_price'].pct_change(periods=10)
        
        # Volume momentum
        df['volume_sma'] = df['volume'].rolling(window=20).mean()
        df['volume_ratio'] = df['volume'] / df['volume_sma']
        
        # Drop NaN values
        df = df.dropna()
        
        logger.info(f"Technical indicators calculated. Dataset size: {len(df)}")
        return df

    def select_features(self, df):
        """
        Select features for model training
        
        Args:
            df: DataFrame with all features
            
        Returns:
            DataFrame with selected features
        """
        self.feature_names = [
            'close_price', 'volume', 'rsi', 'macd', 'macd_signal',
            'ema_12', 'ema_26', 'bb_upper', 'bb_lower', 'sma_20',
            'sma_50', 'sma_200', 'momentum', 'volume_ratio'
        ]
        
        available_features = [f for f in self.feature_names if f in df.columns]
        logger.info(f"Selected {len(available_features)} features")
        
        return df[available_features]

    def scale_data(self, df, fit=True):
        """
        Scale features to 0-1 range
        
        Args:
            df: DataFrame with features
            fit: Whether to fit the scaler
            
        Returns:
            Scaled numpy array
        """
        logger.info(f"Scaling data (fit={fit})...")
        
        if fit:
            scaled = self.scaler.fit_transform(df)
        else:
            scaled = self.scaler.transform(df)
        
        logger.info("Data scaled successfully")
        return scaled

    def create_sequences(self, data, lookback=60):
        """
        Create sequences for LSTM model
        
        Args:
            data: Scaled data array
            lookback: Number of time steps to look back
            
        Returns:
            X (features) and y (targets) arrays
        """
        logger.info(f"Creating sequences with lookback={lookback}...")
        
        X, y = [], []
        for i in range(lookback, len(data)):
            X.append(data[i-lookback:i])
            y.append(data[i, 0])  # Predict close price (first column)
        
        X = np.array(X)
        y = np.array(y)
        
        logger.info(f"Created {len(X)} sequences")
        return X, y

    def inverse_transform_predictions(self, predictions):
        """
        Inverse transform scaled predictions back to original scale
        
        Args:
            predictions: Scaled predictions
            
        Returns:
            Original scale predictions
        """
        # Create array with same shape as original features
        dummy = np.zeros((len(predictions), len(self.feature_names)))
        dummy[:, 0] = predictions.flatten()
        
        # Inverse transform
        original = self.scaler.inverse_transform(dummy)
        
        return original[:, 0]

    def save_scaler(self, filepath='saved_models/scaler.pkl'):
        """Save the fitted scaler"""
        with open(filepath, 'wb') as f:
            pickle.dump(self.scaler, f)
        logger.info(f"Scaler saved to {filepath}")

    def load_scaler(self, filepath='saved_models/scaler.pkl'):
        """Load a fitted scaler"""
        with open(filepath, 'rb') as f:
            self.scaler = pickle.load(f)
        logger.info(f"Scaler loaded from {filepath}")

    def prepare_for_prediction(self, recent_data):
        """
        Prepare recent data for making predictions
        
        Args:
            recent_data: Recent price data (list of lists or DataFrame)
            
        Returns:
            Scaled and shaped data ready for prediction
        """
        if isinstance(recent_data, list):
            recent_data = np.array(recent_data)
        
        if len(recent_data.shape) == 2:
            # Scale the data
            scaled = self.scaler.transform(recent_data)
            # Reshape for LSTM [samples, timesteps, features]
            scaled = scaled.reshape(1, scaled.shape[0], scaled.shape[1])
            return scaled
        
        raise ValueError("Invalid data shape for prediction")


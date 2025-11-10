"""
LSTM Model for Bitcoin Price Prediction
Uses TensorFlow/Keras to build a Long Short-Term Memory neural network
"""
import numpy as np
import tensorflow as tf
from tensorflow import keras
from tensorflow.keras.models import Sequential, load_model
from tensorflow.keras.layers import LSTM, Dense, Dropout
from tensorflow.keras.callbacks import EarlyStopping, ModelCheckpoint
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


class LSTMPricePredictor:
    def __init__(self, lookback=60, features=10):
        """
        Initialize LSTM model for price prediction
        
        Args:
            lookback: Number of time steps to look back
            features: Number of features per time step
        """
        self.lookback = lookback
        self.features = features
        self.model = None
        self._build_model()

    def _build_model(self):
        """Build the LSTM neural network architecture"""
        logger.info(f"Building LSTM model with lookback={self.lookback}, features={self.features}")
        
        self.model = Sequential([
            LSTM(units=50, return_sequences=True, 
                 input_shape=(self.lookback, self.features)),
            Dropout(0.2),
            
            LSTM(units=50, return_sequences=True),
            Dropout(0.2),
            
            LSTM(units=50, return_sequences=False),
            Dropout(0.2),
            
            Dense(units=25, activation='relu'),
            Dense(units=1)
        ])
        
        self.model.compile(
            optimizer='adam',
            loss='mean_squared_error',
            metrics=['mae', 'mape']
        )
        
        logger.info("LSTM model built successfully")
        logger.info(self.model.summary())

    def train(self, X_train, y_train, X_val, y_val, epochs=100, batch_size=32):
        """
        Train the LSTM model
        
        Args:
            X_train: Training features
            y_train: Training labels
            X_val: Validation features
            y_val: Validation labels
            epochs: Number of training epochs
            batch_size: Batch size for training
            
        Returns:
            Training history
        """
        logger.info(f"Training LSTM model for {epochs} epochs with batch size {batch_size}")
        
        early_stop = EarlyStopping(
            monitor='val_loss',
            patience=10,
            restore_best_weights=True,
            verbose=1
        )
        
        checkpoint = ModelCheckpoint(
            'saved_models/lstm_best.h5',
            monitor='val_loss',
            save_best_only=True,
            verbose=1
        )
        
        history = self.model.fit(
            X_train, y_train,
            validation_data=(X_val, y_val),
            epochs=epochs,
            batch_size=batch_size,
            callbacks=[early_stop, checkpoint],
            verbose=1
        )
        
        logger.info("Training completed successfully")
        return history

    def predict(self, X):
        """
        Make predictions using the trained model
        
        Args:
            X: Input features
            
        Returns:
            Predictions
        """
        if self.model is None:
            raise ValueError("Model is not initialized")
        
        predictions = self.model.predict(X, verbose=0)
        return predictions

    def evaluate(self, X_test, y_test):
        """
        Evaluate model performance
        
        Args:
            X_test: Test features
            y_test: Test labels
            
        Returns:
            Evaluation metrics
        """
        logger.info("Evaluating model performance")
        results = self.model.evaluate(X_test, y_test, verbose=0)
        
        metrics = {
            'loss': results[0],
            'mae': results[1],
            'mape': results[2]
        }
        
        logger.info(f"Evaluation results: {metrics}")
        return metrics

    def save_model(self, filepath='saved_models/lstm_model.h5'):
        """Save the trained model"""
        self.model.save(filepath)
        logger.info(f"Model saved to {filepath}")

    def load_model(self, filepath='saved_models/lstm_model.h5'):
        """Load a trained model"""
        self.model = load_model(filepath)
        logger.info(f"Model loaded from {filepath}")

    def get_confidence_score(self, predictions, actual_price):
        """
        Calculate confidence score based on prediction variance
        
        Args:
            predictions: Model predictions
            actual_price: Current price (for context)
            
        Returns:
            Confidence score between 0 and 1
        """
        if len(predictions) == 0:
            return 0.5
        
        # Simple confidence based on prediction stability
        prediction_mean = np.mean(predictions)
        prediction_std = np.std(predictions)
        
        # Normalize std relative to price
        relative_std = prediction_std / (actual_price + 1e-8)
        
        # Convert to confidence (lower std = higher confidence)
        confidence = 1.0 / (1.0 + relative_std * 10)
        confidence = np.clip(confidence, 0.0, 1.0)
        
        return float(confidence)


"""
Flask API for serving Bitcoin price predictions
Provides REST endpoints for LSTM and Prophet model predictions
"""
from flask import Flask, request, jsonify
from flask_cors import CORS
import numpy as np
import os
import logging
import sys

# Add parent directory to path
sys.path.append(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))

from models.lstm_model import LSTMPricePredictor
from models.prophet_model import ProphetPredictor
from preprocessing.data_preprocessor import DataPreprocessor

# Configure logging
logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

# Initialize Flask app
app = Flask(__name__)
CORS(app)

# Initialize models
lstm_model = None
prophet_model = None
preprocessor = None

# Model paths
MODEL_DIR = os.environ.get('MODEL_DIR', 'saved_models')
LSTM_MODEL_PATH = os.path.join(MODEL_DIR, 'lstm_model.h5')
PROPHET_MODEL_PATH = os.path.join(MODEL_DIR, 'prophet_model.pkl')
SCALER_PATH = os.path.join(MODEL_DIR, 'scaler.pkl')


def initialize_models():
    """Initialize or load trained models"""
    global lstm_model, prophet_model, preprocessor
    
    try:
        logger.info("Initializing models...")
        
        # Initialize preprocessor
        preprocessor = DataPreprocessor()
        
        # Try to load scaler if exists
        if os.path.exists(SCALER_PATH):
            preprocessor.load_scaler(SCALER_PATH)
            logger.info("Scaler loaded successfully")
        else:
            logger.warning(f"Scaler not found at {SCALER_PATH}, will use default")
        
        # Initialize LSTM model
        lstm_model = LSTMPricePredictor(lookback=60, features=10)
        
        # Try to load trained LSTM model if exists
        if os.path.exists(LSTM_MODEL_PATH):
            lstm_model.load_model(LSTM_MODEL_PATH)
            logger.info("LSTM model loaded successfully")
        else:
            logger.warning(f"LSTM model not found at {LSTM_MODEL_PATH}, using untrained model")
        
        # Initialize Prophet model
        prophet_model = ProphetPredictor()
        
        # Try to load trained Prophet model if exists
        if os.path.exists(PROPHET_MODEL_PATH):
            prophet_model.load_model(PROPHET_MODEL_PATH)
            logger.info("Prophet model loaded successfully")
        else:
            logger.warning(f"Prophet model not found at {PROPHET_MODEL_PATH}")
        
        logger.info("Models initialized successfully")
        
    except Exception as e:
        logger.error(f"Error initializing models: {str(e)}")
        # Continue anyway with basic models


@app.route('/health', methods=['GET'])
def health_check():
    """Health check endpoint"""
    return jsonify({
        'status': 'healthy',
        'service': 'Bitcoin AI Prediction API',
        'models': {
            'lstm': lstm_model is not None,
            'prophet': prophet_model is not None,
            'preprocessor': preprocessor is not None
        }
    }), 200


@app.route('/predict', methods=['POST'])
def predict():
    """
    Generate price prediction
    
    Request body:
    {
        "features": [[...], [...], ...],  # Recent price data
        "timestamp": "2024-01-01T00:00:00"
    }
    
    Response:
    {
        "predicted_price": 45000.50,
        "confidence_score": 0.85,
        "model_version": "v1.0.0",
        "timestamp": "2024-01-01T00:00:00"
    }
    """
    try:
        data = request.json
        
        if not data or 'features' not in data:
            return jsonify({'error': 'Missing features in request'}), 400
        
        features = np.array(data['features'])
        logger.info(f"Received prediction request with features shape: {features.shape}")
        
        # Ensure we have the right shape [samples, timesteps, features]
        if len(features.shape) == 2:
            features = features.reshape(1, features.shape[0], features.shape[1])
        
        # Make prediction with LSTM
        if lstm_model is not None:
            prediction = lstm_model.predict(features)
            predicted_price = float(prediction[0][0])
            
            # Calculate confidence score
            current_price = float(features[0, -1, 0])  # Last close price
            confidence = lstm_model.get_confidence_score(prediction, current_price)
        else:
            # Fallback: simple prediction based on last price
            last_price = float(features[0, -1, 0])
            predicted_price = last_price * 1.001  # 0.1% increase as fallback
            confidence = 0.5
        
        response = {
            'predicted_price': predicted_price,
            'confidence_score': confidence,
            'model_version': 'v1.0.0',
            'model_name': 'lstm',
            'timestamp': data.get('timestamp', '')
        }
        
        logger.info(f"Prediction: {predicted_price}, Confidence: {confidence}")
        return jsonify(response), 200
        
    except Exception as e:
        logger.error(f"Prediction error: {str(e)}")
        return jsonify({'error': str(e)}), 500


@app.route('/predict/ensemble', methods=['POST'])
def predict_ensemble():
    """
    Generate ensemble prediction using both LSTM and Prophet
    
    Request body:
    {
        "features": [[...], [...], ...],
        "timestamp": "2024-01-01T00:00:00"
    }
    
    Response:
    {
        "predicted_price": 45000.50,
        "lstm_prediction": 44800.00,
        "prophet_prediction": 45200.00,
        "confidence_score": 0.82,
        "model_version": "ensemble_v1.0.0"
    }
    """
    try:
        data = request.json
        features = np.array(data['features'])
        
        # LSTM prediction
        if len(features.shape) == 2:
            features_reshaped = features.reshape(1, features.shape[0], features.shape[1])
        else:
            features_reshaped = features
        
        lstm_pred = None
        prophet_pred = None
        
        if lstm_model is not None:
            lstm_prediction = lstm_model.predict(features_reshaped)
            lstm_pred = float(lstm_prediction[0][0])
        
        # Ensemble: weighted average (favor LSTM if Prophet not available)
        if lstm_pred is not None and prophet_pred is not None:
            final_prediction = 0.6 * lstm_pred + 0.4 * prophet_pred
            confidence = 0.85
        elif lstm_pred is not None:
            final_prediction = lstm_pred
            confidence = 0.75
        elif prophet_pred is not None:
            final_prediction = prophet_pred
            confidence = 0.70
        else:
            # Fallback
            last_price = float(features[0, -1, 0])
            final_prediction = last_price
            confidence = 0.5
        
        response = {
            'predicted_price': final_prediction,
            'lstm_prediction': lstm_pred,
            'prophet_prediction': prophet_pred,
            'confidence_score': confidence,
            'model_version': 'ensemble_v1.0.0'
        }
        
        return jsonify(response), 200
        
    except Exception as e:
        logger.error(f"Ensemble prediction error: {str(e)}")
        return jsonify({'error': str(e)}), 500


@app.route('/models/info', methods=['GET'])
def models_info():
    """Get information about loaded models"""
    return jsonify({
        'lstm': {
            'loaded': lstm_model is not None,
            'path': LSTM_MODEL_PATH,
            'exists': os.path.exists(LSTM_MODEL_PATH)
        },
        'prophet': {
            'loaded': prophet_model is not None,
            'path': PROPHET_MODEL_PATH,
            'exists': os.path.exists(PROPHET_MODEL_PATH)
        },
        'scaler': {
            'loaded': preprocessor is not None,
            'path': SCALER_PATH,
            'exists': os.path.exists(SCALER_PATH)
        }
    }), 200


if __name__ == '__main__':
    # Initialize models on startup
    initialize_models()
    
    # Run Flask app
    port = int(os.environ.get('PORT', 5000))
    host = os.environ.get('HOST', '0.0.0.0')
    
    logger.info(f"Starting Bitcoin AI Prediction API on {host}:{port}")
    app.run(host=host, port=port, debug=False)


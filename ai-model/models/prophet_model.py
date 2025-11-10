"""
Prophet Model for Bitcoin Price Prediction
Uses Facebook Prophet for time series forecasting
"""
from prophet import Prophet
import pandas as pd
import pickle
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


class ProphetPredictor:
    def __init__(self):
        """Initialize Prophet model for time series forecasting"""
        self.model = Prophet(
            changepoint_prior_scale=0.05,
            seasonality_prior_scale=10,
            seasonality_mode='multiplicative',
            daily_seasonality=True,
            weekly_seasonality=True,
            yearly_seasonality=True
        )
        logger.info("Prophet model initialized")

    def prepare_data(self, df):
        """
        Prepare data for Prophet (needs 'ds' and 'y' columns)
        
        Args:
            df: DataFrame with 'timestamp' and 'close_price' columns
            
        Returns:
            DataFrame formatted for Prophet
        """
        logger.info(f"Preparing data for Prophet: {len(df)} rows")
        
        if 'timestamp' not in df.columns or 'close_price' not in df.columns:
            raise ValueError("DataFrame must have 'timestamp' and 'close_price' columns")
        
        prophet_df = df[['timestamp', 'close_price']].copy()
        prophet_df.columns = ['ds', 'y']
        prophet_df['ds'] = pd.to_datetime(prophet_df['ds'])
        
        logger.info("Data prepared successfully")
        return prophet_df

    def add_regressors(self, df):
        """
        Add technical indicators as regressors
        
        Args:
            df: DataFrame with regressor columns
        """
        if 'volume' in df.columns:
            self.model.add_regressor('volume')
            logger.info("Added 'volume' as regressor")
        
        if 'rsi' in df.columns:
            self.model.add_regressor('rsi')
            logger.info("Added 'rsi' as regressor")
        
        if 'macd' in df.columns:
            self.model.add_regressor('macd')
            logger.info("Added 'macd' as regressor")

    def train(self, df):
        """
        Train Prophet model
        
        Args:
            df: DataFrame with 'ds' and 'y' columns
        """
        logger.info("Training Prophet model...")
        self.model.fit(df)
        logger.info("Prophet model trained successfully")

    def predict(self, periods=24, freq='H'):
        """
        Make future predictions
        
        Args:
            periods: Number of periods to forecast
            freq: Frequency ('H' for hourly, 'D' for daily)
            
        Returns:
            DataFrame with predictions
        """
        logger.info(f"Making predictions for {periods} {freq} periods")
        
        future = self.model.make_future_dataframe(periods=periods, freq=freq)
        forecast = self.model.predict(future)
        
        # Return only relevant columns
        result = forecast[['ds', 'yhat', 'yhat_lower', 'yhat_upper']].tail(periods)
        
        logger.info("Predictions generated successfully")
        return result

    def get_components(self):
        """Get model components (trend, seasonality, etc.)"""
        return self.model.plot_components()

    def get_confidence_score(self, forecast):
        """
        Calculate confidence score from prediction interval width
        
        Args:
            forecast: Forecast DataFrame with yhat_lower and yhat_upper
            
        Returns:
            Confidence score between 0 and 1
        """
        if forecast.empty:
            return 0.5
        
        # Calculate relative uncertainty
        latest_pred = forecast.iloc[-1]
        pred_value = latest_pred['yhat']
        pred_lower = latest_pred['yhat_lower']
        pred_upper = latest_pred['yhat_upper']
        
        interval_width = pred_upper - pred_lower
        relative_width = interval_width / (pred_value + 1e-8)
        
        # Convert to confidence (narrower interval = higher confidence)
        confidence = 1.0 / (1.0 + relative_width)
        confidence = max(0.0, min(1.0, confidence))
        
        return float(confidence)

    def save_model(self, filepath='saved_models/prophet_model.pkl'):
        """Save the trained model"""
        with open(filepath, 'wb') as f:
            pickle.dump(self.model, f)
        logger.info(f"Prophet model saved to {filepath}")

    def load_model(self, filepath='saved_models/prophet_model.pkl'):
        """Load a trained model"""
        with open(filepath, 'rb') as f:
            self.model = pickle.load(f)
        logger.info(f"Prophet model loaded from {filepath}")

    def evaluate(self, df, horizon='1 days'):
        """
        Evaluate model using cross-validation
        
        Args:
            df: Historical data
            horizon: Forecast horizon
            
        Returns:
            Performance metrics
        """
        from prophet.diagnostics import cross_validation, performance_metrics
        
        logger.info(f"Evaluating model with horizon={horizon}")
        
        df_cv = cross_validation(self.model, horizon=horizon)
        df_metrics = performance_metrics(df_cv)
        
        metrics = {
            'mae': df_metrics['mae'].mean(),
            'rmse': df_metrics['rmse'].mean(),
            'mape': df_metrics['mape'].mean()
        }
        
        logger.info(f"Evaluation metrics: {metrics}")
        return metrics


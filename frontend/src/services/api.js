import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api/v1';

const apiClient = axios.create({
  baseURL: API_BASE_URL,
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json',
  },
});

export const predictionAPI = {
  getLatestPrediction: (symbol = 'BTCUSDT', horizon = '1h') =>
    apiClient.get(`/predictions/latest?symbol=${symbol}&horizon=${horizon}`),
  
  generatePrediction: (symbol = 'BTCUSDT', horizon = '1h') =>
    apiClient.post('/predictions/generate', { symbol, horizon }),
};

export const dataAPI = {
  getHistoricalData: (symbol = 'BTCUSDT', interval = '1h', limit = 100) =>
    apiClient.get(`/data/historical?symbol=${symbol}&interval=${interval}&limit=${limit}`),
  
  getLatestPrice: (symbol = 'BTCUSDT') =>
    apiClient.get(`/data/latest?symbol=${symbol}`),
};

export const healthAPI = {
  checkHealth: () => apiClient.get('/health'),
};

export default apiClient;

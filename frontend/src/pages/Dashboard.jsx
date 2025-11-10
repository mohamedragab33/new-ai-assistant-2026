import React, { useEffect, useState } from 'react';
import { Container, Grid, Paper, Typography, Box, CircularProgress } from '@mui/material';
import PriceChart from '../components/PriceChart';
import PredictionCard from '../components/PredictionCard';
import { predictionAPI, dataAPI } from '../services/api';

const Dashboard = () => {
  const [loading, setLoading] = useState(true);
  const [prediction, setPrediction] = useState(null);
  const [currentPrice, setCurrentPrice] = useState(null);
  const [error, setError] = useState(null);

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 60000);
    return () => clearInterval(interval);
  }, []);

  const fetchData = async () => {
    try {
      setError(null);
      const [predRes, priceRes] = await Promise.all([
        predictionAPI.getLatestPrediction(),
        dataAPI.getLatestPrice()
      ]);
      setPrediction(predRes.data);
      setCurrentPrice(priceRes.data);
      setLoading(false);
    } catch (err) {
      console.error('Error fetching data:', err);
      setError('Failed to load data. Please try again.');
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" minHeight="100vh">
        <CircularProgress />
      </Box>
    );
  }

  if (error) {
    return (
      <Container maxWidth="xl">
        <Box my={4}>
          <Typography color="error">{error}</Typography>
        </Box>
      </Container>
    );
  }

  return (
    <Container maxWidth="xl" sx={{ mt: 4, mb: 4 }}>
      <Typography variant="h3" gutterBottom>
        Bitcoin AI Price Prediction Dashboard
      </Typography>
      
      <Grid container spacing={3}>
        <Grid item xs={12} md={6}>
          <PredictionCard prediction={prediction} currentPrice={currentPrice} />
        </Grid>
        
        <Grid item xs={12}>
          <Paper sx={{ p: 2, height: 450 }}>
            <Typography variant="h6" gutterBottom>
              Price History & Predictions
            </Typography>
            <PriceChart />
          </Paper>
        </Grid>
      </Grid>
    </Container>
  );
};

export default Dashboard;

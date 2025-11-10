import React from 'react';
import { Card, CardContent, Typography, Box } from '@mui/material';
import TrendingUpIcon from '@mui/icons-material/TrendingUp';
import TrendingDownIcon from '@mui/icons-material/TrendingDown';

const PredictionCard = ({ prediction, currentPrice }) => {
  if (!prediction || !currentPrice) {
    return null;
  }

  const predictedPrice = parseFloat(prediction.predictedPrice);
  const current = parseFloat(currentPrice.closePrice);
  const priceDiff = predictedPrice - current;
  const percentChange = ((priceDiff / current) * 100).toFixed(2);
  const isUp = priceDiff > 0;

  return (
    <Card sx={{ minHeight: 200, bgcolor: isUp ? '#1b5e20' : '#b71c1c' }}>
      <CardContent>
        <Typography variant="h5" component="div" gutterBottom>
          Next Hour Prediction
        </Typography>
        <Box display="flex" alignItems="center" gap={1}>
          {isUp ? <TrendingUpIcon fontSize="large" /> : <TrendingDownIcon fontSize="large" />}
          <Typography variant="h3">
            ${predictedPrice.toLocaleString(undefined, {minimumFractionDigits: 2, maximumFractionDigits: 2})}
          </Typography>
        </Box>
        <Typography variant="body1" sx={{ mt: 2 }}>
          Current: ${current.toLocaleString(undefined, {minimumFractionDigits: 2, maximumFractionDigits: 2})}
        </Typography>
        <Typography variant="body2">
          {isUp ? '+' : ''}{percentChange}% ({isUp ? '+' : ''}${Math.abs(priceDiff).toFixed(2)})
        </Typography>
        <Typography variant="caption" display="block" sx={{ mt: 2 }}>
          Confidence: {prediction.confidenceScore ? (prediction.confidenceScore * 100).toFixed(1) : 'N/A'}%
        </Typography>
        <Typography variant="caption" display="block">
          Model: {prediction.modelName} ({prediction.modelVersion})
        </Typography>
      </CardContent>
    </Card>
  );
};

export default PredictionCard;

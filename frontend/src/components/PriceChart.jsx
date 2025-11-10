import React, { useEffect, useState } from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';
import { CircularProgress, Box } from '@mui/material';
import { dataAPI } from '../services/api';

const PriceChart = () => {
  const [chartData, setChartData] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    fetchData();
    const interval = setInterval(fetchData, 60000);
    return () => clearInterval(interval);
  }, []);

  const fetchData = async () => {
    try {
      const response = await dataAPI.getHistoricalData('BTCUSDT', '1h', 48);
      const formatted = response.data.map(item => ({
        timestamp: new Date(item.timestamp).toLocaleTimeString(),
        price: parseFloat(item.closePrice),
      })).reverse();
      setChartData(formatted);
      setLoading(false);
    } catch (error) {
      console.error('Error fetching chart data:', error);
      setLoading(false);
    }
  };

  if (loading) {
    return (
      <Box display="flex" justifyContent="center" alignItems="center" height={400}>
        <CircularProgress />
      </Box>
    );
  }

  return (
    <ResponsiveContainer width="100%" height={400}>
      <LineChart data={chartData}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="timestamp" />
        <YAxis domain={['auto', 'auto']} />
        <Tooltip />
        <Legend />
        <Line type="monotone" dataKey="price" stroke="#f7931a" name="Bitcoin Price (USD)" strokeWidth={2} />
      </LineChart>
    </ResponsiveContainer>
  );
};

export default PriceChart;

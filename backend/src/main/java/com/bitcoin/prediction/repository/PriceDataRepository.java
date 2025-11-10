package com.bitcoin.prediction.repository;

import com.bitcoin.prediction.model.entity.PriceData;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PriceDataRepository extends JpaRepository<PriceData, Long> {

    List<PriceData> findTop60BySymbolOrderByTimestampDesc(String symbol);
    
    List<PriceData> findTop200BySymbolOrderByTimestampDesc(String symbol);
    
    List<PriceData> findBySymbolAndTimestampBetweenOrderByTimestampDesc(
            String symbol, LocalDateTime start, LocalDateTime end);
    
    Optional<PriceData> findFirstBySymbolOrderByTimestampDesc(String symbol);
    
    @Query("SELECT pd FROM PriceData pd WHERE pd.symbol = :symbol AND pd.timestamp >= :since ORDER BY pd.timestamp DESC")
    List<PriceData> findRecentBySymbol(@Param("symbol") String symbol, @Param("since") LocalDateTime since);
    
    @Query("SELECT COUNT(pd) FROM PriceData pd WHERE pd.symbol = :symbol AND pd.timestamp >= :since")
    long countRecentData(@Param("symbol") String symbol, @Param("since") LocalDateTime since);
}

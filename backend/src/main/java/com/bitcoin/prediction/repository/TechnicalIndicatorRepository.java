package com.bitcoin.prediction.repository;

import com.bitcoin.prediction.model.entity.TechnicalIndicator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface TechnicalIndicatorRepository extends JpaRepository<TechnicalIndicator, Long> {

    Optional<TechnicalIndicator> findFirstBySymbolOrderByTimestampDesc(String symbol);
    
    List<TechnicalIndicator> findBySymbolAndTimestampBetweenOrderByTimestampDesc(
            String symbol, LocalDateTime start, LocalDateTime end);
    
    @Query("SELECT ti FROM TechnicalIndicator ti WHERE ti.symbol = :symbol AND ti.timestamp >= :since ORDER BY ti.timestamp DESC")
    List<TechnicalIndicator> findRecentBySymbol(@Param("symbol") String symbol, @Param("since") LocalDateTime since);
    
    @Query("SELECT ti FROM TechnicalIndicator ti WHERE ti.symbol = :symbol ORDER BY ti.timestamp DESC LIMIT 1")
    Optional<TechnicalIndicator> findLatestBySymbol(@Param("symbol") String symbol);
}

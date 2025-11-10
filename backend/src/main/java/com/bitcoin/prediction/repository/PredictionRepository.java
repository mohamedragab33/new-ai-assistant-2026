package com.bitcoin.prediction.repository;

import com.bitcoin.prediction.model.entity.Prediction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface PredictionRepository extends JpaRepository<Prediction, Long> {

    Optional<Prediction> findFirstByModelNameOrderByPredictionTimestampDesc(String modelName);
    
    List<Prediction> findByPredictionTimestampBetweenOrderByPredictionTimestampDesc(
            LocalDateTime start, LocalDateTime end);
    
    List<Prediction> findByModelNameAndPredictionTimestampAfterOrderByPredictionTimestampDesc(
            String modelName, LocalDateTime since);
    
    @Query("SELECT p FROM Prediction p WHERE p.predictionTimestamp >= :since ORDER BY p.predictionTimestamp DESC")
    List<Prediction> findRecentPredictions(@Param("since") LocalDateTime since);
    
    @Query("SELECT p FROM Prediction p WHERE p.actualPrice IS NOT NULL AND p.predictionTimestamp >= :since")
    List<Prediction> findCompletedPredictions(@Param("since") LocalDateTime since);
    
    @Query("SELECT AVG(ABS(p.predictionError)) FROM Prediction p WHERE p.modelName = :modelName AND p.actualPrice IS NOT NULL AND p.predictionTimestamp >= :since")
    Double calculateAverageError(@Param("modelName") String modelName, @Param("since") LocalDateTime since);
}

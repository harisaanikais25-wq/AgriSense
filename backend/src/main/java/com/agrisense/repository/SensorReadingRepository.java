package com.agrisense.repository;
import com.agrisense.model.SensorReading;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface SensorReadingRepository extends JpaRepository<SensorReading,Long> {
    List<SensorReading> findByPlotIdOrderByObservedAtDesc(Long id); Optional<SensorReading> findFirstByPlotIdOrderByObservedAtDesc(Long id);
}

package com.agrisense.repository;
import com.agrisense.model.WeatherRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface WeatherRecordRepository extends JpaRepository<WeatherRecord,Long> {
    List<WeatherRecord> findByPlotIdOrderByWeatherDateAsc(Long id); Optional<WeatherRecord> findByPlotIdAndWeatherDateAndSource(Long id,LocalDate date,String source);
}

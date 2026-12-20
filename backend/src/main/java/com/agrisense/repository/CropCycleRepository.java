package com.agrisense.repository;
import com.agrisense.model.CropCycle;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface CropCycleRepository extends JpaRepository<CropCycle,Long> {
    Optional<CropCycle> findByPlotIdAndActiveTrue(Long plotId); List<CropCycle> findByPlotIdOrderByCreatedAtDesc(Long id);
}

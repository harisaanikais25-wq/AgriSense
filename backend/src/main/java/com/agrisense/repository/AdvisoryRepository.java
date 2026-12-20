package com.agrisense.repository;
import com.agrisense.model.Advisory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface AdvisoryRepository extends JpaRepository<Advisory,Long> {
    List<Advisory> findByPlotIdOrderByCreatedAtDesc(Long id);
}

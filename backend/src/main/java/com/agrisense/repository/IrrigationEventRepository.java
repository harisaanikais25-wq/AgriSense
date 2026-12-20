package com.agrisense.repository;
import com.agrisense.model.IrrigationEvent;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface IrrigationEventRepository extends JpaRepository<IrrigationEvent,Long> {
    List<IrrigationEvent> findByPlotIdOrderByOccurredAtDesc(Long id);
}

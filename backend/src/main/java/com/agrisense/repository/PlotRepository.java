package com.agrisense.repository;
import com.agrisense.model.Plot;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface PlotRepository extends JpaRepository<Plot,Long> {
    List<Plot> findByFarmIdIn(Collection<Long> ids);
}

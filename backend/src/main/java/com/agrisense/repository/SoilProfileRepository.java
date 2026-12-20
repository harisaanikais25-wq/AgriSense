package com.agrisense.repository;
import com.agrisense.model.SoilProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface SoilProfileRepository extends JpaRepository<SoilProfile,Long> {
    Optional<SoilProfile> findByPlotId(Long plotId);
}

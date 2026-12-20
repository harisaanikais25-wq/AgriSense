package com.agrisense.repository;
import com.agrisense.model.Farm;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface FarmRepository extends JpaRepository<Farm,Long> {
    List<Farm> findByFarmerIdIn(Collection<Long> ids); List<Farm> findByFarmerId(Long id);
}

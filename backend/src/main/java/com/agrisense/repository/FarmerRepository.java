package com.agrisense.repository;
import com.agrisense.model.Farmer;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface FarmerRepository extends JpaRepository<Farmer,Long> {
    Optional<Farmer> findByUserId(Long userId); List<Farmer> findByFpoId(Long fpoId);
}

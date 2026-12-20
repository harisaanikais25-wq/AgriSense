package com.agrisense.repository;
import com.agrisense.model.Crop;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface CropRepository extends JpaRepository<Crop,Long> {
    
}

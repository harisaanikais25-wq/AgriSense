package com.agrisense.repository;
import com.agrisense.model.Fpo;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface FpoRepository extends JpaRepository<Fpo,Long> {
    
}

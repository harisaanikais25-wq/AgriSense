package com.agrisense.repository;
import com.agrisense.model.KcReference;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface KcReferenceRepository extends JpaRepository<KcReference,Long> {
    Optional<KcReference> findByCropIdAndStage(Long cropId,String stage);
}

package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="crop_cycles")
public class CropCycle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long plotId;
    public Long cropId;
    public String stage;
    public LocalDate plantedOn;
    public Boolean active;
}

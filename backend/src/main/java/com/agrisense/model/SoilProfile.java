package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="soil_profiles")
public class SoilProfile {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long plotId;
    public Double lowerMoisture;
    public Double upperMoisture;
}

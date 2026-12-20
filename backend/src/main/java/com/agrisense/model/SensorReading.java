package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="sensor_readings")
public class SensorReading {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long plotId;
    public Double moisture;
    public Double temperature;
    public Double ph;
    public String source;
    public Instant observedAt;
}

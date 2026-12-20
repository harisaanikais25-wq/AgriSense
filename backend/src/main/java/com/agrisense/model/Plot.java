package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="plots")
public class Plot {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long farmId;
    public String name;
    public String location;
    public Double areaHectares;
    public Double latitude;
    public Double longitude;
    public String soilType;
    public String irrigationMethod;
}

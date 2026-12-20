package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="weather_records")
public class WeatherRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long plotId;
    public LocalDate weatherDate;
    public Instant fetchedAt;
    public Double temperature;
    public Double rainfall;
    public Double et0;
    public Double currentTemperature;
    public Double currentPrecipitation;
    public String source;
}

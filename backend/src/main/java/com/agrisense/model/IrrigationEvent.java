package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="irrigation_events")
public class IrrigationEvent {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long plotId;
    public Double volumeLitres;
    public String notes;
    public Instant occurredAt;
}

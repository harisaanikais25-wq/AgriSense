package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="crops")
public class Crop {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public String name;
}

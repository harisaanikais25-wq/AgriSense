package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="farmers")
public class Farmer {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long userId;
    public Long fpoId;
    public String name;
    public String location;
}

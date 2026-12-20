package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="farms")
public class Farm {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long farmerId;
    public String name;
    public String location;
}

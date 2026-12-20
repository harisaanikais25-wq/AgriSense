package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="kc_references")
public class KcReference {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long cropId;
    public String stage;
    public Double coefficient;
    public String source;
}

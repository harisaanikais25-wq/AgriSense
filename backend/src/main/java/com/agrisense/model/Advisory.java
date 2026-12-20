package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="advisories")
public class Advisory {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long plotId;
    public String title;
    public String priority;
    public String explanation;
    public String dataUsed;
}

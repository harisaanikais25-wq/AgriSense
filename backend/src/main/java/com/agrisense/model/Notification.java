package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="notifications")
public class Notification {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public Long userId;
    public Long plotId;
    public String message;
    public Boolean read;
}

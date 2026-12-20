package com.agrisense.model;
import jakarta.persistence.*;
import java.time.*;
@Entity
@Table(name="users")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY)
    public Long id;
    @Column(nullable=false, updatable=false)
    public Instant createdAt = Instant.now();
    public String name;
    public String email;
    public String role;
    public Long fpoId;
}

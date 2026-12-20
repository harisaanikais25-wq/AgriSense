package com.agrisense.repository;
import com.agrisense.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.*;
import java.time.*;
public interface UserRepository extends JpaRepository<User,Long> {
    List<User> findByFpoId(Long fpoId);
}

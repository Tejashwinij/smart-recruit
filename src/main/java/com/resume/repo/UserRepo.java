package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface UserRepo extends org.springframework.data.jpa.repository.JpaRepository<User,Long> { Optional<User> findByEmail(String email); }

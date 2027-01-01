package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface ScreeningResultRepo extends org.springframework.data.jpa.repository.JpaRepository<ScreeningResult,Long> { Optional<ScreeningResult> findByApplication(Application a); }

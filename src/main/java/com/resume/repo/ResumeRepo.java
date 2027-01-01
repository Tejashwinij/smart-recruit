package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface ResumeRepo extends org.springframework.data.jpa.repository.JpaRepository<Resume,Long> { Optional<Resume> findTopByCandidateOrderByIdDesc(User u); }

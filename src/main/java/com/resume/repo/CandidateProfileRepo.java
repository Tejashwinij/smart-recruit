package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface CandidateProfileRepo extends org.springframework.data.jpa.repository.JpaRepository<CandidateProfile,Long> { Optional<CandidateProfile> findByUser(User u); }

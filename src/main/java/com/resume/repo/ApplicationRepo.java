package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface ApplicationRepo extends org.springframework.data.jpa.repository.JpaRepository<Application,Long> { List<Application> findByCandidate(User u); List<Application> findByJobRecruiter(User u); boolean existsByJobAndCandidate(Job j, User u); }

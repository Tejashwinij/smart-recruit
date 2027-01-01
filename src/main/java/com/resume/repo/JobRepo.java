package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface JobRepo extends org.springframework.data.jpa.repository.JpaRepository<Job,Long> { List<Job> findByRecruiter(User u); List<Job> findByPublishedTrue(); }

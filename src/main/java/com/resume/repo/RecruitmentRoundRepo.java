package com.resume.repo;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
public interface RecruitmentRoundRepo extends org.springframework.data.jpa.repository.JpaRepository<RecruitmentRound,Long> { List<RecruitmentRound> findByApplicationOrderById(Application a); }

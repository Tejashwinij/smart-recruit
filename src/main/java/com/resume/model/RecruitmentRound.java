package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="recruitment_rounds") @Getter @Setter
public class RecruitmentRound extends Base {
@ManyToOne(optional=false) private Application application; @Enumerated(EnumType.STRING) private Status stage; private String notes; private LocalDateTime createdAt=LocalDateTime.now();
}

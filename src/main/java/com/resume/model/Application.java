package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="applications",uniqueConstraints=@UniqueConstraint(columnNames={"job_id","candidate_id"})) @Getter @Setter
public class Application extends Base {
 @ManyToOne(optional=false) private Job job;
 @ManyToOne(optional=false) private User candidate;
 @ManyToOne(optional=false) private Resume resume;
 @Enumerated(EnumType.STRING) private Status status=Status.APPLIED;
 private LocalDateTime appliedAt=LocalDateTime.now();
}

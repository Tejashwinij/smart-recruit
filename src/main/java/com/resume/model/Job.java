package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="jobs") @Getter @Setter
public class Job extends Base {
@ManyToOne(optional=false) private User recruiter; private String title,location,qualifications; @Column(length=4000) private String description; private int minExperience; private boolean published;
@OneToMany(mappedBy="job",cascade=CascadeType.ALL,orphanRemoval=true,fetch=FetchType.EAGER) private Set<RequiredSkill> skills=new LinkedHashSet<>();
}

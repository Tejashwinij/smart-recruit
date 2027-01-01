package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="resumes") @Getter @Setter
public class Resume extends Base {
@ManyToOne(optional=false) private User candidate; private String fileName,email,phone; private double experience; @Column(length=2000) private String education;
@Lob @Column(columnDefinition="LONGBLOB") private byte[] content;
@OneToMany(mappedBy="resume",cascade=CascadeType.ALL,fetch=FetchType.EAGER) private Set<ExtractedSkill> skills=new LinkedHashSet<>();
}

package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="extracted_skills") @Getter @Setter
public class ExtractedSkill extends Base {
@ManyToOne(optional=false) private Resume resume; private String name;
}

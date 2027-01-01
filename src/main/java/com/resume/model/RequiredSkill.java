package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="required_skills") @Getter @Setter
public class RequiredSkill extends Base {
@ManyToOne(optional=false) private Job job; private String name;
}

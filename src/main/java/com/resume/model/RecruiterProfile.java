package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="recruiter_profiles") @Getter @Setter
public class RecruiterProfile extends Base {
@OneToOne(optional=false) private User user; private String company="";
}

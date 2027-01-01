package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="candidate_profiles") @Getter @Setter
public class CandidateProfile extends Base {
@OneToOne(optional=false) private User user; private String phone="",location="",headline="";
}

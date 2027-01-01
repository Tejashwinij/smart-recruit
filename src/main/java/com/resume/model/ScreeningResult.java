package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="screening_results") @Getter @Setter
public class ScreeningResult extends Base {
@OneToOne(optional=false) private Application application; private double score; @Column(length=2000) private String matched,missing;
}

package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@Entity @Table(name="users") @Getter @Setter
public class User extends Base {
@Column(unique=true,nullable=false) private String email; private String password,name; @Enumerated(EnumType.STRING) private Role role;
}

package com.resume.model;
import com.resume.model.*;import jakarta.persistence.*;import lombok.*;import java.util.*;import java.time.*;
@MappedSuperclass @Getter @Setter
public abstract class Base { @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; }

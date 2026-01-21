package com.example.entity;

import com.example.enums.Shift;
import com.example.enums.YearLevel;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.Set;

@Entity
@Getter
@Setter
@ToString(exclude = {"exam", "department","supervisors"})
@Table(name ="subjects")
public class Subject {
    @Id @GeneratedValue
    private Long id;
    private String name;
    @Column(unique = true)
    private String code;

    @Enumerated(EnumType.STRING)
    private YearLevel yearLevel;

    @ManyToOne
    private Exam exam;

    @ManyToOne
    private Department department;

    @ManyToMany(mappedBy = "subjectsTaught")
    private Set<Supervisor> supervisors;

    private LocalDate date;

    @Enumerated(EnumType.STRING)
    private Shift shift;

}

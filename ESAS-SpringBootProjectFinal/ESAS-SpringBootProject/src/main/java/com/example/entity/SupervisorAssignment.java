package com.example.entity;

import com.example.DTOs.SupervisorDTO;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;

@Entity
@Getter
@Setter
@ToString(exclude = {"supervisor" ,"block", "exam", "subject" })
@Table(name ="supervisor_assignment",
        uniqueConstraints = @UniqueConstraint(columnNames = {"supervisor_id", "block_id", "exam_id"}))
public class SupervisorAssignment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    private Supervisor supervisor;

    @ManyToOne
    private Block block;

    @ManyToOne
    private Exam exam;

    @ManyToOne
    private Subject subject;

    private LocalDate date;

}

package com.example.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Getter
@Setter
@ToString(exclude = {"student","exam","subject","block","group"})
@Table(name="seating")
public class Seating {
    @Id @GeneratedValue
    private Long id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "exam_id", nullable = false)
    private Exam exam;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    @ManyToOne
    @JoinColumn(name = "block_id", nullable = false)
    private Block block;

    private int seatRow;
    private int seatColumn;
    private int seatNumber;

    @ManyToOne
    @JoinColumn(name = "seating_group_id")
    private SeatingGroup seatingGroup;

    public String getSeatNumber(){
        return String.valueOf(seatNumber);
    }

}

package com.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.LocalDate;
import java.util.List;

@Entity
@Getter
@Setter
@ToString(exclude = {"subjects","seatings"})
@Table(name="exam")
public class Exam {
    @Id @GeneratedValue
    private Long id;
    private String name;
    private LocalDate date;

    @OneToMany(mappedBy = "exam")
    private List<Subject> subjects;

    @OneToMany(mappedBy = "exam")
    private List<Seating> seatings;

}

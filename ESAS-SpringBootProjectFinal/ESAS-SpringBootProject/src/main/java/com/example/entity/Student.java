package com.example.entity;

import com.example.enums.YearLevel;
import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.List;

@Entity
@Getter
@Setter
@ToString(exclude = {"department","seatings"})
@Table(name="student",
        uniqueConstraints = @UniqueConstraint(columnNames = {"department", "yearLevel", "rollNo"})
)
public class Student {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;
        private String name;
        private String prn;
        private String rollNo;

        @Enumerated(EnumType.STRING)
        private YearLevel yearLevel;
        @ManyToOne
        private Department department;
        @OneToMany(mappedBy = "student")
        private List<Seating> seatings;


}

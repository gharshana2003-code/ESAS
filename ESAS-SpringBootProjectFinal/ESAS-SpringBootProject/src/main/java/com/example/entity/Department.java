package com.example.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@ToString(exclude = {"students","subjects","supervisors","blocks"})
@Table(name="department")
public class Department {
    @Id @GeneratedValue
    private Long id;
    private String name;

    @OneToMany(mappedBy = "department")
    private List<Student> students;

    @OneToMany(mappedBy = "department")
    private List<Subject> subjects;

    @OneToMany(mappedBy = "department")
    private List<Supervisor> supervisors;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY)
    private List<Block> blocks = new ArrayList<>();
}

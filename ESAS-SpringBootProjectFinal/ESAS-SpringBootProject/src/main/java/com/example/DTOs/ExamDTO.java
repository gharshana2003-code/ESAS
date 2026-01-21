package com.example.DTOs;

import lombok.Data;

import java.time.LocalDate;

@Data
public class ExamDTO {
    private Long id;
    private String name;
    private LocalDate date;
    //private String description;
}

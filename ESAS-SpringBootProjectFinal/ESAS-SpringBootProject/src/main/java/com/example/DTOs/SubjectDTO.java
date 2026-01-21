package com.example.DTOs;

import com.example.enums.Shift;
import com.example.enums.YearLevel;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SubjectDTO {
    private Long id;
    private String name;
    private String code;
    private Long departmentId;
    //private String departmentName;
    private Long examId;
    private YearLevel yearLevel;
    private LocalDate date;
    private Shift shift;
}

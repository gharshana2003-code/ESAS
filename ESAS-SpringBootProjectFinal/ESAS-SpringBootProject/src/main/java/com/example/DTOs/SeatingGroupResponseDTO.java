package com.example.DTOs;

import com.example.enums.Shift;
import com.example.enums.YearLevel;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

@Getter
@Setter
public class SeatingGroupResponseDTO {
    private Long id;
    private String name;
    private String examName;
    private String subjectName;
    private String departmentName;
    private YearLevel yearLevel;
    private String blockName;
    private LocalDate date;
    private Shift shift;
}

package com.example.DTOs;

import com.example.enums.Shift;
import com.example.enums.YearLevel;
import lombok.Getter;
import lombok.Setter;
import org.springframework.cglib.core.Local;

import java.time.LocalDate;
import java.time.Year;

@Getter
@Setter
public class SeatingGroupDTO {
    private Long id;
    private String name;
    private String examName;
    private String subjectName;
    private String departmentName;
    private YearLevel yearLevel;
    private Long blockId;
    private String blockName;

}

package com.example.DTOs;

import com.example.enums.YearLevel;
import lombok.Data;

import java.time.Year;
import java.util.List;

@Data
public class SeatingRequestDTO {
    private Long examId;
    private Long departmentId;
    private YearLevel yearLevel;
    private List<Long> blockIds;
    private Long subjectId;


    //private Long studentId;
//    private int rowNumber;
//    private int columnNumber;


    //private List<Long> subjectIds;
}

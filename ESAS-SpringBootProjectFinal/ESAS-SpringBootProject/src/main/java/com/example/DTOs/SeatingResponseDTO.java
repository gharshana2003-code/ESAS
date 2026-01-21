package com.example.DTOs;

import com.example.enums.Shift;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SeatingResponseDTO {
    private Long id;
    private Long studentId;
    private String studentName;
    private String rollNo;
    private String prn;
    private String subjectName;
    private String blockName;
    private String seatNumber;
    private Long seatingGroupId;
    private String examName;
    private String subjectCode;
    private LocalDate subjectDate;
    private Shift shift;
    private String studentDepartmentName;
    private String blockDepartmentName;

}

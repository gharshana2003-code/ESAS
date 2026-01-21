package com.example.DTOs;

import com.example.enums.Shift;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDate;

@Data
public class SupervisorAssignmentResponseDTO {
    private Long id;
    private String supervisorName;
    private String blockName;
    private String examName;
    private String subjectName;
    private LocalDate subjectDate;
    private Shift subjectShift;

    public SupervisorAssignmentResponseDTO(Long id, String supervisorName, String blockName, String examName, String subjectName, LocalDate subjectDate, Shift subjectShift) {
        this.id = id;
        this.supervisorName = supervisorName;
        this.blockName = blockName;
        this.examName = examName;
        this.subjectName = subjectName;
        this.subjectDate = subjectDate;
        this.subjectShift = subjectShift;
    }

}

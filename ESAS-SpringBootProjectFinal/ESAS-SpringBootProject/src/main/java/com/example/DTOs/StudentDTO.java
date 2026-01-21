package com.example.DTOs;

import com.example.enums.YearLevel;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class StudentDTO {
    private Long id;

    @NotBlank
    private String name;
    @NotBlank
    private String rollNo;
    @NotBlank
    private String prn;
    @NotNull
    private Long departmentId;
    //private String departmentName;
    @NotNull
    private YearLevel yearLevel;
}

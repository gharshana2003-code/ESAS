package com.example.DTOs;

import lombok.Data;

import java.util.List;

@Data
public class SupervisorDTO {
    private Long id;
    private String name;
    private String email;
    private Long departmentId;
    //private String departmentName;
    private List<Long> teachingSubjects;

}

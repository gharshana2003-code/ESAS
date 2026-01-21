package com.example.DTOs;

import lombok.Data;

@Data
public class BlockDTO {
    private Long id;
    private String name;
    private Long supervisorId;
    //private String supervisorName;
    private Long departmentId;
    //private String departmentName;
    public BlockDTO() {
    }
    public BlockDTO(Long id, String name){
        this.id = id;
        this.name = name;

    }
}

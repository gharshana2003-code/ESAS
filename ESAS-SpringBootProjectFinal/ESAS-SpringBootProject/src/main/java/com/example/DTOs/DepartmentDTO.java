package com.example.DTOs;

import lombok.Data;

import java.util.List;

@Data
public class DepartmentDTO {
    private Long id;
    private String name;
    private List<BlockSummaryDTO> blocks;

}

package com.example.DTOs;

import lombok.Data;

@Data
public class BlockSummaryDTO {
    private Long id;
    private String name;

    public BlockSummaryDTO(Long id, String name){
        this.id = id;
        this.name = name;
    }
}

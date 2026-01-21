package com.example.DTOs;

import lombok.Data;

@Data
public class SeatingUpdateDTO {
    private String prn;
    private String rollNo;
    private Integer seatNumber;
    private String studentName;
}

package com.example.controller;

import com.example.DTOs.SeatingGroupDTO;
import com.example.DTOs.SeatingGroupResponseDTO;
import com.example.DTOs.SeatingResponseDTO;
import com.example.DTOs.SubjectDTO;
import com.example.entity.SeatingGroup;
import com.example.enums.Shift;
import com.example.enums.YearLevel;
import com.example.repository.SeatingGroupRepository;
import com.example.service.SeatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/seating-groups")
public class SeatingGroupController {

    @Autowired
    private SeatingGroupRepository seatingGroupRepository;
@Autowired
private SeatingService seatingService;

    @GetMapping
    public List<SeatingGroupDTO> getAllSeatingGroups() {
        return seatingGroupRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }



    private SeatingGroupDTO convertToDTO(SeatingGroup group) {
        SeatingGroupDTO dto = new SeatingGroupDTO();
        dto.setId(group.getId());
        dto.setName(group.getName());
        dto.setExamName(group.getExam().getName());
        dto.setSubjectName(group.getSubject().getName());
        dto.setBlockId(group.getBlock() != null ? group.getBlock().getId() : null);
        dto.setBlockName(group.getBlock() != null ? group.getBlock().getName() : null);


        String departments = group.getSeatings()
                .stream()
                .map(seating -> seating.getStudent().getDepartment().getName())
                .distinct()
                .sorted()
                .collect(Collectors.joining(", "));

        dto.setDepartmentName(departments);


        dto.setYearLevel(group.getYearLevel());
        return dto;
    }
    @GetMapping("/filter")
    public List<SeatingGroupResponseDTO> filterGroupsByDateAndShift(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam Shift shift
    ) {
        return seatingService.getGroupsByDateAndShift(date, shift);
    }



}

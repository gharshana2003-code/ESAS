package com.example.controller;

import com.example.DTOs.SupervisorAssignmentDTO;
import com.example.DTOs.SupervisorAssignmentResponseDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.entity.SupervisorAssignment;
import com.example.enums.Shift;
import com.example.service.SupervisorAssignmentService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/assignments")
public class SupervisorAssignmentController {

    private final SupervisorAssignmentService assignmentService;

    public SupervisorAssignmentController(SupervisorAssignmentService assignmentService) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<String> assignSupervisor(@RequestBody SupervisorAssignmentDTO dto) {
        try {
            assignmentService.assignSupervisorToBlock(dto);
            return ResponseEntity.ok("Supervisor assigned successfully");
        } catch (DuplicateResourceException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }

    }
    @PostMapping("/assign/auto/{examId}")
    public ResponseEntity<?> assignAutomatically(@PathVariable Long examId) {
        assignmentService.autoAssignSupervisorsToExam(examId);
        return ResponseEntity.ok("Supervisors assigned automatically.");
    }
    @GetMapping("/exam/{examId}")
    public List<SupervisorAssignmentResponseDTO> getAssignmentsForExam(
            @PathVariable Long examId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(required = false) Shift shift) {

        return assignmentService.getAssignmentsByExamAndFilters(examId,date, shift);

    }
    @PutMapping("/{id}")
    public ResponseEntity<String> updateAssignment(
            @PathVariable Long id,
            @RequestBody SupervisorAssignmentDTO dto) {
        assignmentService.updateAssignment(id, dto);
        return ResponseEntity.ok("Assignment updated successfully");
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteAssignment(@PathVariable Long id) {
        assignmentService.deleteAssignment(id);
        return ResponseEntity.ok("Assignment deleted successfully");
    }

}

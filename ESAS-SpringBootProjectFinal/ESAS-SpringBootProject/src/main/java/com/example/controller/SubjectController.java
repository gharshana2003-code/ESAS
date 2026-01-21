package com.example.controller;

import com.example.DTOs.SubjectDTO;
import com.example.entity.Subject;
import com.example.enums.Shift;
import com.example.enums.YearLevel;
import com.example.service.SubjectService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.PublicKey;
import java.time.LocalDate;
import java.time.Year;
import java.time.format.DateTimeParseException;
import java.util.List;

@RestController
@RequestMapping("/subjects")
public class SubjectController {
    private final SubjectService subjectService;
    public SubjectController(SubjectService subjectService){
        this.subjectService = subjectService;
    }

    @GetMapping
    public ResponseEntity<List<SubjectDTO>> getAllSubjects(){
        return ResponseEntity.ok(subjectService.getAllSubjects());
    }
    @GetMapping("/{id}")
    public ResponseEntity<SubjectDTO> getSubjectById(@PathVariable Long id){
        return ResponseEntity.ok(subjectService.getSubjectById(id));
    }
    @PostMapping
    public ResponseEntity<SubjectDTO> createSubject(@RequestBody SubjectDTO subjectDTO){
        return ResponseEntity.ok(subjectService.createSubject(subjectDTO));
    }
    @PutMapping("/{id}")
    public ResponseEntity<SubjectDTO> updateSubject(@PathVariable Long id, @RequestBody SubjectDTO subjectDTO) {
        return ResponseEntity.ok(subjectService.updateSubject(id, subjectDTO));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {
        subjectService.deleteSubject(id);
        return ResponseEntity.noContent().build();
    }


    @GetMapping("/filter")
    public ResponseEntity<List<SubjectDTO>> getSubjectByExamDepartmentYear(
            @RequestParam Long examId,
            @RequestParam(required = false) Long departmentId,
            @RequestParam YearLevel yearLevel
    ) {
        List<SubjectDTO> filteredSubjects;

        if (departmentId != null) {
            filteredSubjects = subjectService.getSubjectsByExamDepartmentAndYear(examId, departmentId, yearLevel);
        } else {
            filteredSubjects = subjectService.getSubjectsByExamAndYear(examId, yearLevel); // <-- You'll need this method
        }

        return ResponseEntity.ok(filteredSubjects);
    }

    @GetMapping("/filter/date-shift")
    public ResponseEntity<?> getFilteredSubjects(
            @RequestParam Long examId,
            @RequestParam String date,
            @RequestParam Shift shift) {

        try {
            LocalDate parsedDate = LocalDate.parse(date);
            List<Subject> subjects = subjectService.getSubjectsByFilters(examId, parsedDate, shift);
            return ResponseEntity.ok(subjects);
        } catch (DateTimeParseException e) {
            return ResponseEntity.badRequest().body("Invalid date format. Use YYYY-MM-DD.");
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body("Invalid shift value.");
        }
    }
    @GetMapping("/byYear/{yearLevel}")
    public ResponseEntity<List<SubjectDTO>> getSubjectsByYear(@PathVariable YearLevel yearLevel) {
        return ResponseEntity.ok(subjectService.getSubjectsByYear(yearLevel));
    }




}

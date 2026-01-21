package com.example.controller;

import com.example.DTOs.ExamDTO;
import com.example.entity.Exam;
import com.example.service.ExamService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/exams")
public class ExamController {
    private final ExamService examService;
    public ExamController(ExamService examService){
        this.examService = examService;
    }

    @PostMapping
    public ResponseEntity<ExamDTO> createExam(@RequestBody ExamDTO examDTO){
        ExamDTO createdExam = examService.createExam(examDTO);
        return new ResponseEntity<>(createdExam, HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<ExamDTO> getExam(@PathVariable Long id){
        ExamDTO exam = examService.getExamById(id);
        return exam != null ?
                new ResponseEntity<>(exam,HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    @GetMapping
    public ResponseEntity<List<ExamDTO>> getAllExams(){
        List<ExamDTO> exams = examService.getAllExams();
        return new ResponseEntity<>(exams,HttpStatus.OK);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExamDTO> updateExam(@PathVariable Long id, @RequestBody ExamDTO examDTO){
        ExamDTO updatedExam = examService.updateExam(id,examDTO);
        return updatedExam != null ?
                new ResponseEntity<>(updatedExam,HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExam(@PathVariable Long id){
        examService.deleteExam(id);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}

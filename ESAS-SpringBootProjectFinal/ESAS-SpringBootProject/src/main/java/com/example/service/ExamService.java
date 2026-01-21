package com.example.service;

import com.example.DTOs.ExamDTO;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.Exam;
import com.example.repository.ExamRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ExamService {
    @Autowired
    private ExamRepository examRepository;


    public List<ExamDTO> getAllExams(){
        return examRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public ExamDTO getExamById(Long id){
        Exam exam = examRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Exam not found with id "+id));
        return convertToDTO(exam);
    }
    public ExamDTO createExam(ExamDTO dto){
        Exam exam = convertToEntity(dto);
        Exam saved = examRepository.save(exam);
        return convertToDTO(saved);
    }
    public ExamDTO updateExam(Long id, ExamDTO dto){
        Exam exam = examRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Exam not found with id "+id));
        exam.setName(dto.getName());
        exam.setDate(dto.getDate());
        Exam updated = examRepository.save(exam);
        return convertToDTO(updated);
    }
    public void deleteExam(Long id){
        Exam exam = examRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Exam not found with id "+id));
        examRepository.delete(exam);
    }

    private ExamDTO convertToDTO(Exam exam){
         ExamDTO dto = new ExamDTO();
         dto.setId(exam.getId());
         dto.setName(exam.getName());
         dto.setDate(exam.getDate());
         return dto;
    }
    private Exam convertToEntity(ExamDTO dto){
        Exam exam = new Exam();
        exam.setName(dto.getName());
        exam.setDate(dto.getDate());
        return exam;
    }
}

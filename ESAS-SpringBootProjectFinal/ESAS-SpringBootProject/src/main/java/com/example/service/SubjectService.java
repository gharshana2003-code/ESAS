package com.example.service;

import com.example.DTOs.SubjectDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.Department;
import com.example.entity.Exam;
import com.example.entity.Subject;
import com.example.enums.Shift;
import com.example.enums.YearLevel;
import com.example.repository.DepartmentRepository;
import com.example.repository.ExamRepository;
import com.example.repository.SubjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SubjectService {
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    public List<SubjectDTO> getAllSubjects() {
        return subjectRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public SubjectDTO getSubjectById(Long id) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id " + id));
        return toDTO(subject);
    }
    public List<SubjectDTO> getSubjectsByExamDepartmentAndYear(Long examId, Long departmentId, YearLevel yearLevel){
        return subjectRepository.findByExamIdAndDepartmentIdAndYearLevel(examId,departmentId,yearLevel)
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    // get subjects by date and shift
    public List<Subject> getSubjectsByFilters(Long examId, LocalDate date, Shift shift) {
        return subjectRepository.findByExamIdAndDateAndShift(
                examId, date, shift);
    }
    public List<SubjectDTO> getSubjectsByExamAndYear(Long examId, YearLevel yearLevel) {
        List<Subject> subjects = subjectRepository.findByExamIdAndYearLevel(examId, yearLevel);
        return subjects.stream().map(this::toDTO).collect(Collectors.toList());
    }


    public SubjectDTO createSubject(SubjectDTO dto) {
        if (subjectRepository.existsByCode(dto.getCode())) {
            throw new DuplicateResourceException("Subject code already exists");
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + dto.getDepartmentId()));
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id " + dto.getExamId()));

        // NEW CONSTRAINT VALIDATION
        List<Subject> conflicts = subjectRepository
                .findByExamIdAndDepartmentIdAndYearLevelAndDateAndShift(
                        dto.getExamId(),
                        dto.getDepartmentId(),
                        dto.getYearLevel(),
                        dto.getDate(),
                        dto.getShift()
                );
        if (!conflicts.isEmpty()) {
            throw new DuplicateResourceException("A subject for the same exam, department, year, date and shift already exists.");
        }

        Subject subject = new Subject();
        subject.setName(dto.getName());
        subject.setYearLevel(dto.getYearLevel());
        subject.setExam(exam);
        subject.setDepartment(department);
        subject.setCode(dto.getCode());
        subject.setDate(dto.getDate());
        subject.setShift(dto.getShift());

        Subject saved = subjectRepository.save(subject);
        return toDTO(saved);
    }

    public List<SubjectDTO> getSubjectsByExamDeptYearDateShift(
            Long examId, Long departmentId, YearLevel yearLevel, LocalDate date, Shift shift) {

        List<Subject> subjects = subjectRepository.findByExamIdAndDateAndShift(
                examId, date, shift);

        return subjects.stream()
                .map(subject -> toDTO(subject))
                .collect(Collectors.toList());
    }


    public SubjectDTO updateSubject(Long id, SubjectDTO dto) {
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id " + id));

        // Prevent duplicate subject code (excluding the current subject)
        if (subjectRepository.existsByCodeAndIdNot(dto.getCode(), id)) {
            throw new DuplicateResourceException("Subject code must be unique. Another subject already has this code.");
        }

        // Check for same date + shift conflict (excluding the current subject)
        List<Subject> conflicts = subjectRepository
                .findByExamIdAndDepartmentIdAndYearLevelAndDateAndShift(
                        dto.getExamId(),
                        dto.getDepartmentId(),
                        dto.getYearLevel(),
                        dto.getDate(),
                        dto.getShift()
                );
        boolean conflictExists = conflicts.stream().anyMatch(s -> !s.getId().equals(id));
        if (conflictExists) {
            throw new DuplicateResourceException("A subject for this department and year is already scheduled on this date and shift for the selected exam.");
        }

        subject.setName(dto.getName());
        subject.setYearLevel(dto.getYearLevel());
        subject.setCode(dto.getCode());
        subject.setShift(dto.getShift());
        subject.setDate(dto.getDate());

        if (dto.getDepartmentId() != null) {
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + dto.getDepartmentId()));
            subject.setDepartment(department);
        }

        if (dto.getExamId() != null) {
            Exam exam = examRepository.findById(dto.getExamId())
                    .orElseThrow(() -> new ResourceNotFoundException("Exam not found with id " + dto.getExamId()));
            subject.setExam(exam);
        }

        Subject updatedSubject = subjectRepository.save(subject);
        return toDTO(updatedSubject);
    }

    public void deleteSubject(Long id){
        Subject subject = subjectRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Subject not found with id "+id));
        subjectRepository.delete(subject);
    }
    public List<SubjectDTO> getSubjectsByYear(YearLevel yearLevel) {
        List<Subject> subjects = subjectRepository.findByYearLevel(yearLevel);
        return subjects.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    private SubjectDTO toDTO(Subject subject){
        SubjectDTO dto = new SubjectDTO();
        dto.setId(subject.getId());
        dto.setName(subject.getName());
        dto.setYearLevel(subject.getYearLevel());
        dto.setCode(subject.getCode());
        dto.setDate(subject.getDate());
        dto.setShift(subject.getShift());


        if(subject.getDepartment() != null){
            dto.setDepartmentId(subject.getDepartment().getId());
           // dto.setDepartmentName(subject.getDepartment().getName());
        }
        dto.setExamId(subject.getExam() != null ? subject.getExam().getId() : null);

        return dto;
    }
}

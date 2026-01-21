package com.example.service;

import com.example.DTOs.SeatingGroupResponseDTO;
import com.example.DTOs.SeatingRequestDTO;
import com.example.DTOs.SeatingResponseDTO;
import com.example.DTOs.SeatingUpdateDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.*;
import com.example.enums.Shift;
import com.example.enums.YearLevel;
import com.example.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SeatingService {
    @Autowired
    private SeatingRepository seatingRepository;
    @Autowired
    private StudentRepository studentRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private BlockRepository blockRepository;
    @Autowired
    private ExamRepository examRepository;
    @Autowired
    private SeatingGroupRepository seatingGroupRepository;
    @Autowired
    private DepartmentRepository departmentRepository;


    public List<SeatingResponseDTO> getAllSeatings() {
        return seatingRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public SeatingResponseDTO getSeatingById(Long id) {
        Seating seating = seatingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seating not found "));
        return convertToDTO(seating);
    }

    public List<SeatingResponseDTO> getSeatingByExam(Long examId){
        List<Seating> seatings = seatingRepository.findByExamId(examId);
        return seatings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public List<SeatingResponseDTO> getSeatingByGroup(Long groupId) {
        List<Seating> seatings = seatingRepository.findBySeatingGroup_Id(groupId);
        return seatings.stream().map(this::convertToDTO).collect(Collectors.toList());
    }


    @Transactional
    public Seating updateSeating(Long id, SeatingUpdateDTO dto) {
        Seating seating = seatingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seating not found"));

        Student student = seating.getStudent();
        Long seatingGroupId = seating.getSeatingGroup().getId();
        if (dto.getSeatNumber() < 1 || dto.getSeatNumber() > 30) {
            throw new DuplicateResourceException("Seat number must be between 1 and 30");
        }


        // Check for duplicate seat number within the same seating group
        List<Seating> existingSeatNumbers = seatingRepository.findBySeatNumberAndSeatingGroup_Id(dto.getSeatNumber(), seatingGroupId);
        boolean duplicateSeatNumberExists = existingSeatNumbers.stream()
                .anyMatch(seat -> !seat.getId().equals(id));
        if (duplicateSeatNumberExists) {
            throw new DuplicateResourceException("Seat number already exists in this seating group");
        }

        // Check for duplicate PRN within the same seating group
        List<Seating> existingPRNs = seatingRepository.findByStudent_PrnAndSeatingGroup_Id(dto.getPrn(), seatingGroupId);
        boolean duplicatePRNExists = existingPRNs.stream()
                .anyMatch(seat -> !seat.getId().equals(id));
        if (duplicatePRNExists) {
            throw new DuplicateResourceException("PRN already exists in this seating group");
        }

        // Check for duplicate roll number within the same seating group
        List<Seating> existingRollNos = seatingRepository.findByStudent_RollNoAndSeatingGroup_Id(dto.getRollNo(), seatingGroupId);
        boolean duplicateRollNoExists = existingRollNos.stream()
                .anyMatch(seat -> !seat.getId().equals(id));
        if (duplicateRollNoExists) {
            throw new DuplicateResourceException("Roll number already exists in this seating group");
        }

        // Now safe to update
        seating.setSeatNumber(dto.getSeatNumber());
        student.setPrn(dto.getPrn());
        student.setRollNo(dto.getRollNo());
        student.setName(dto.getStudentName());

        return seatingRepository.save(seating);
    }


    public void deleteSeatingGroup(Long id) {
        SeatingGroup group = seatingGroupRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Seating Group not found"));
        seatingGroupRepository.delete(group);
    }


    private SeatingResponseDTO convertToDTO(Seating seating){
        SeatingResponseDTO dto = new SeatingResponseDTO();
        dto.setId(seating.getId());
        dto.setStudentId(seating.getStudent().getId());
        dto.setStudentName(seating.getStudent().getName());
        dto.setRollNo(seating.getStudent().getRollNo());
        dto.setPrn(seating.getStudent().getPrn());
        dto.setSubjectName(seating.getSubject().getName());
        dto.setBlockName(seating.getBlock().getName());
        dto.setSeatNumber(seating.getSeatNumber());
        dto.setSeatingGroupId(seating.getSeatingGroup().getId());
         dto.setSubjectCode(seating.getSubject().getCode());
         dto.setExamName(seating.getExam().getName());
         dto.setSubjectDate(seating.getSubject().getDate());
         dto.setShift(seating.getSubject().getShift());
        dto.setStudentDepartmentName(seating.getStudent().getDepartment().getName());
        dto.setBlockDepartmentName(seating.getBlock().getDepartment().getName());

        return dto;
    }




    @Transactional
    public List<SeatingResponseDTO> autoAssignSeats(SeatingRequestDTO requestDTO) {
        // 0. Check if seating already exists for exam and subject
        List<Seating> existingSeating = seatingRepository.findByExamIdAndSubjectId(
                requestDTO.getExamId(), requestDTO.getSubjectId()
        );
        if (!existingSeating.isEmpty()) {
            return existingSeating.stream().map(this::convertToDTO).collect(Collectors.toList());
        }

        // 1. Fetch entities
        Exam exam = examRepository.findById(requestDTO.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));
        Subject subject = subjectRepository.findById(requestDTO.getSubjectId())
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));
        YearLevel year = requestDTO.getYearLevel();

        // 2. Fetch all students of that year level and sort and department
        List<Student> allStudents = studentRepository.findByDepartmentIdAndYearLevelOrderByRollNo(
                subject.getDepartment().getId(),
                subject.getYearLevel()
        );
        if (allStudents.isEmpty()) {
            throw new DuplicateResourceException("No students found for year " + subject.getDepartment().getName() + " - " + subject.getYearLevel());
        }

        allStudents.sort(Comparator
                .comparing((Student s) -> s.getDepartment().getName())
                .thenComparing(Student::getRollNo)
        );

        // 3. Prepare blocks and assign students
        List<Block> blocks = blockRepository.findAllById(requestDTO.getBlockIds());
        List<Seating> finalSeatings = new ArrayList<>();
        int studentIndex = 0;

        for (Block block : blocks) {
            // 👉 create a new group per block
            SeatingGroup group = new SeatingGroup();
            group.setName("Group-" + block.getName() + "-" + exam.getName() + "-" + subject.getName());
            group.setExam(exam);
            group.setSubject(subject);
            group.setYearLevel(year);
            group.setCreatedAt(LocalDateTime.now());
            group.setBlock(block);
            seatingGroupRepository.save(group);

            int blockCapacity = 30; // or dynamic from block.getCapacity()
            int existingSeatCount = (int) seatingRepository.countByBlockIdAndSubject_Shift(
                    block.getId(), subject.getShift()
            );
            int seatNumber = existingSeatCount + 1;



            while (seatNumber <= blockCapacity && studentIndex < allStudents.size()) {
                Student student = allStudents.get(studentIndex);

                Seating seating = new Seating();
                seating.setStudent(student);
                seating.setExam(exam);
                seating.setSubject(subject);
                seating.setBlock(block);
                seating.setSeatingGroup(group);
                seating.setSeatNumber(seatNumber++);

                finalSeatings.add(seating);
                studentIndex++;
            }

            if (studentIndex >= allStudents.size()) break;
        }

        seatingRepository.saveAll(finalSeatings);

        return finalSeatings.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<SeatingGroupResponseDTO> getGroupsByDateAndShift(LocalDate date, Shift shift) {
        List<SeatingGroup> groups = seatingGroupRepository.findBySubject_DateAndSubject_Shift(date, shift);

        return groups.stream().map(group -> {
            SeatingGroupResponseDTO dto = new SeatingGroupResponseDTO();
            dto.setId(group.getId());
            dto.setName(group.getName());
            dto.setExamName(group.getExam().getName());
            dto.setSubjectName(group.getSubject().getName());

            String deptName;
            if (group.getDepartment() != null) {
                deptName = group.getDepartment().getName();
            } else if (group.getSeatings() != null && !group.getSeatings().isEmpty()) {
                // Pick the first student's department (assuming consistency)
                deptName = group.getSeatings().get(0).getStudent().getDepartment().getName();
            } else {
                deptName = "All Departments";
            }
            dto.setDepartmentName(deptName);

            dto.setYearLevel(group.getYearLevel());
            dto.setBlockName(group.getBlock().getName());
            dto.setShift(group.getSubject().getShift());
            dto.setDate(group.getSubject().getDate());

            return dto;
        }).collect(Collectors.toList());
    }



}



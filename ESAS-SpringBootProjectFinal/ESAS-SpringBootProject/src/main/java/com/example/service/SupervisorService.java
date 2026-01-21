package com.example.service;

import com.example.DTOs.BlockDTO;
import com.example.DTOs.SupervisorAssignmentDTO;
import com.example.DTOs.SupervisorDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.ExceptionHandling.SupervisorNotFoundException;
import com.example.entity.Block;
import com.example.entity.Department;
import com.example.entity.Subject;
import com.example.entity.Supervisor;
import com.example.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SupervisorService {
    @Autowired
    private SupervisorRepository supervisorRepository;
    @Autowired
    private DepartmentRepository departmentRepository;
    @Autowired
    private SubjectRepository subjectRepository;
    @Autowired
    private ExamRepository examRepository;
    @Autowired
    private BlockRepository blockRepository;


    public List<SupervisorDTO> getAllSupervisors(){
        return supervisorRepository.findAll()
                .stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }
    public SupervisorDTO getSupervisorById(Long id){
        Supervisor supervisor = supervisorRepository.findById(id)
                .orElseThrow(()-> new SupervisorNotFoundException("Supervisor not found with id "+id));
        return toDTO(supervisor);
    }

    public SupervisorDTO createSupervisor(SupervisorDTO dto){
        Supervisor supervisor = new Supervisor();
        supervisor.setName(dto.getName());
        supervisor.setEmail(dto.getEmail());

        if(dto.getDepartmentId() != null){
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(()-> new ResourceNotFoundException("Department not found with id "+dto.getDepartmentId()));
            supervisor.setDepartment(department);
        }
        if(dto.getTeachingSubjects() != null && !dto.getTeachingSubjects().isEmpty()){
            List<Subject> subjects = subjectRepository.findByIdIn(dto.getTeachingSubjects());
            if(subjects.isEmpty()){
                throw new RuntimeException("No subjects found for the provided names "+dto.getTeachingSubjects());
            }
            supervisor.setSubjectsTaught(new HashSet<>(subjects));
        }

        Supervisor saved = supervisorRepository.save(supervisor);
        return toDTO(saved);
    }

    public SupervisorDTO updateSupervisor(Long id, SupervisorDTO dto){
        Supervisor supervisor = supervisorRepository.findById(id)
                .orElseThrow(()-> new SupervisorNotFoundException("Supervisor not found with id "+id));
        supervisor.setName(dto.getName());
        supervisor.setEmail(dto.getEmail());
        if(dto.getDepartmentId() != null){
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(()-> new ResourceNotFoundException("Department not found with id "+id));
            supervisor.setDepartment(department);
        }
        if(dto.getTeachingSubjects() !=null && !dto.getTeachingSubjects().isEmpty()){
            List<Subject> subjects = subjectRepository.findByIdIn(dto.getTeachingSubjects());
            if(subjects.isEmpty()){
                throw new RuntimeException("No subjects found for the provided name "+dto.getTeachingSubjects());
            }
            supervisor.setSubjectsTaught(new HashSet<>(subjects));
        }

        Supervisor updated = supervisorRepository.save(supervisor);
        return toDTO(updated);
    }

    public void deleteSupervisor(Long id){
        Supervisor supervisor = supervisorRepository.findById(id)
                        .orElseThrow(()-> new DuplicateResourceException("Supervisor nor found"));

        // Break many to many link with subjects
        if(supervisor.getSubjectsTaught() != null){
            supervisor.getSubjectsTaught().clear();
        }
        supervisorRepository.deleteById(id);
    }
//    public void assignSupervisorToBlock(SupervisorAssignmentDTO dto){
//        Supervisor supervisor = supervisorRepository.findById(dto.getSupervisorId())
//                .orElseThrow(()-> new ResourceNotFoundException("Supervisor not found with id"+dto.getSupervisorId()));
//        Block block = blockRepository.findById(dto.getBlockId())
//                .orElseThrow(()-> new ResourceNotFoundException("Block not found"));
//        Subject subject = subjectRepository.findById(dto.getSubjectId())
//                .orElseThrow(()-> new ResourceNotFoundException("Subject not found"));
//
//        // check if supervisor teaches the subject
//        if(supervisor.getSubjectsTaught().contains(subject)){
//            throw new RuntimeException("Supervisor cannot supervise a subject they teach: "+subject.getName());
//
//        }
//        block.setSupervisor(supervisor);
//        supervisor.setBlock(block);
//
//        blockRepository.save(block);
//        supervisorRepository.save(supervisor);
//    }

    private SupervisorDTO toDTO(Supervisor supervisor){
        SupervisorDTO dto = new SupervisorDTO();
        dto.setId(supervisor.getId());
        dto.setName(supervisor.getName());
        dto.setEmail(supervisor.getEmail());
        if(supervisor.getDepartment() != null){
            dto.setDepartmentId(supervisor.getDepartment().getId());
            //dto.setDepartmentName(supervisor.getDepartment().getName());
        }
        if(supervisor.getSubjectsTaught() != null && !supervisor.getSubjectsTaught().isEmpty()){
            dto.setTeachingSubjects(
                    supervisor.getSubjectsTaught()
                            .stream()
                            .map(Subject::getId)
                            .collect(Collectors.toList())
            );
        }

        return dto;
    }


}

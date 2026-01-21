package com.example.service;

import com.example.DTOs.SupervisorAssignmentDTO;
import com.example.DTOs.SupervisorAssignmentResponseDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.*;
import com.example.enums.Shift;
import com.example.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class SupervisorAssignmentService {

    @Autowired
    private SupervisorRepository supervisorRepository;

    @Autowired
    private BlockRepository blockRepository;

    @Autowired
    private ExamRepository examRepository;

    @Autowired
    private SubjectRepository subjectRepository;

    @Autowired
    private SupervisorAssignmentRepository assignmentRepository;
    @Autowired
    private SeatingGroupRepository seatingGroupRepository;

    public void assignSupervisorToBlock(SupervisorAssignmentDTO dto) {
        Supervisor supervisor = supervisorRepository.findById(dto.getSupervisorId())
                .orElseThrow(() -> new RuntimeException("Supervisor not found"));
        Block block = blockRepository.findById(dto.getBlockId())
                .orElseThrow(() -> new RuntimeException("Block not found"));
        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new RuntimeException("Exam not found"));

        Subject subject = null;
        if (dto.getSubjectId() != null) {
            subject = subjectRepository.findById(dto.getSubjectId())
                    .orElseThrow(() -> new RuntimeException("Subject not found"));

            // prevent supervisor from supervising their own subject
            if (supervisor.getSubjectsTaught().contains(subject)) {
                throw new DuplicateResourceException("Supervisor cannot supervise an exam for a subject they teach");
            }
            //  Check if block already has a supervisor for that date & shift
            List<SupervisorAssignmentResponseDTO> existingAssignments = assignmentRepository
                    .findDTOByBlockIdAndSubjectDateAndSubjectShift(
                            block.getId(), subject.getDate(), subject.getShift());

            if (!existingAssignments.isEmpty()) {
                throw new DuplicateResourceException("Block already has a supervisor assigned for this date and shift.");
            }

            // Check for conflicts on the same date and shift
            List<SupervisorAssignmentResponseDTO> conflicts = assignmentRepository
                    .findBySupervisorIdAndSubjectDateAndSubjectShift(
                            supervisor.getId(), subject.getDate(), subject.getShift());

            if (!conflicts.isEmpty()) {
                throw new RuntimeException("Supervisor already assigned on this date and shift.");
            }
        }

        SupervisorAssignment assignment = new SupervisorAssignment();
        assignment.setSupervisor(supervisor);
        assignment.setBlock(block);
        assignment.setExam(exam);
        assignment.setSubject(subject);

        assignmentRepository.save(assignment);
    }

    public List<SupervisorAssignmentResponseDTO> getAssignmentsByExamAndFilters(Long examId, LocalDate date, Shift shift) {
        if (date != null && shift != null) {
            return assignmentRepository.findByExamIdAndSubjectDateAndSubjectShift(examId, date, shift);
        } else if (date != null) {
            return assignmentRepository.findByExamIdAndSubjectDate(examId, date);
        } else {
            return assignmentRepository.findByExamId(examId);
        }
    }
    @Transactional
    public SupervisorAssignmentResponseDTO updateAssignment(Long id, SupervisorAssignmentDTO dto) {
        SupervisorAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Assignment not found"));

        Supervisor supervisor = supervisorRepository.findById(dto.getSupervisorId())
                .orElseThrow(() -> new ResourceNotFoundException("Supervisor not found"));

        Block block = blockRepository.findById(dto.getBlockId())
                .orElseThrow(() -> new ResourceNotFoundException("Block not found"));

        Exam exam = examRepository.findById(dto.getExamId())
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

        Subject subject = null;
        if (dto.getSubjectId() != null) {
            subject = subjectRepository.findById(dto.getSubjectId())
                    .orElseThrow(() -> new ResourceNotFoundException("Subject not found"));

            // Prevent supervisor from supervising their own subject
            if (supervisor.getSubjectsTaught().contains(subject)) {
                throw new DuplicateResourceException("Supervisor cannot supervise a subject they teach");
            }

            // Check for conflicts on the same date and shift, excluding current assignment
            List<SupervisorAssignmentResponseDTO> conflicts = assignmentRepository
                    .findBySupervisorIdAndSubjectDateAndSubjectShift(
                            supervisor.getId(), subject.getDate(), subject.getShift());

            boolean hasConflict = conflicts.stream()
                    .anyMatch(c -> !c.getId().equals(id));

            if (hasConflict) {
                throw new DuplicateResourceException("Supervisor already assigned on this date and shift.");
            }
        }

        // Set updated values
        assignment.setSupervisor(supervisor);
        assignment.setBlock(block);
        assignment.setExam(exam);
        assignment.setSubject(subject);

        assignmentRepository.save(assignment);

        return new SupervisorAssignmentResponseDTO(
                assignment.getId(),
                supervisor.getName(),
                block.getName(),
                exam.getName(),
                subject != null ? subject.getName() : null,
                subject != null ? subject.getDate() : null,
                subject != null ? subject.getShift() : null
        );
    }

    public void deleteAssignment(Long id) {
        SupervisorAssignment assignment = assignmentRepository.findById(id)
                .orElseThrow(() -> new DuplicateResourceException("Assignment not found"));
        assignmentRepository.delete(assignment);
    }
    @Transactional
    public void autoAssignSupervisorsToExam(Long examId) {
        Exam exam = examRepository.findById(examId)
                .orElseThrow(() -> new ResourceNotFoundException("Exam not found"));

        List<SeatingGroup> seatingGroups = seatingGroupRepository.findByExamId(examId);
        List<Supervisor> allSupervisors = supervisorRepository.findAll();

        // Group seating groups by date and shift
        Map<LocalDate, Map<Shift, List<SeatingGroup>>> grouped = seatingGroups.stream()
                .filter(sg -> sg.getSubject() != null && sg.getSubject().getDate() != null && sg.getSubject().getShift() != null)
                .collect(Collectors.groupingBy(
                        sg -> sg.getSubject().getDate(),
                        Collectors.groupingBy(sg -> sg.getSubject().getShift())
                ));

        // Track which supervisors were assigned yesterday
        Set<Long> assignedYesterday = new HashSet<>();

        // Sort dates in order
        List<LocalDate> sortedDates = new ArrayList<>(grouped.keySet());
        Collections.sort(sortedDates);

        for (LocalDate date : sortedDates) {
            Map<Shift, List<SeatingGroup>> shiftGroups = grouped.get(date);

            for (Shift shift : shiftGroups.keySet()) {
                List<SeatingGroup> groups = shiftGroups.get(shift);

                // Track supervisors already assigned in this shift
                Set<Long> assignedThisShift = assignmentRepository.findAll().stream()
                        .filter(a -> a.getDate() != null && a.getSubject() != null)
                        .filter(a -> a.getDate().equals(date) && a.getSubject().getShift() == shift)
                        .map(a -> a.getSupervisor().getId())
                        .collect(Collectors.toSet());

                for (SeatingGroup group : groups) {
                    Subject subject = group.getSubject();
                    Block block = group.getBlock();

                    if (subject == null || block == null) continue;

                    String key = block.getId() + "-" + date + "-" + shift;

                    // Skip if already assigned
                    boolean alreadyAssigned = assignmentRepository
                            .findDTOByBlockIdAndSubjectDateAndSubjectShift(block.getId(), date, shift)
                            .size() > 0;
                    if (alreadyAssigned) continue;

                    // Filter eligible supervisors
                    List<Supervisor> eligible = allSupervisors.stream()
                            .filter(sup -> !assignedThisShift.contains(sup.getId()))
                            .filter(sup -> sup.getSubjectsTaught().stream()
                                    .noneMatch(taught -> taught.getId().equals(subject.getId())))
                            .filter(sup -> assignmentRepository
                                    .findBySupervisorIdAndSubjectDateAndSubjectShift(sup.getId(), date, shift)
                                    .isEmpty())
                            .sorted((s1, s2) -> {
                                boolean s1AssignedYesterday = assignedYesterday.contains(s1.getId());
                                boolean s2AssignedYesterday = assignedYesterday.contains(s2.getId());

                                // Prioritize supervisors NOT assigned yesterday
                                if (s1AssignedYesterday && !s2AssignedYesterday) return 1;
                                if (!s1AssignedYesterday && s2AssignedYesterday) return -1;

                                // Tie-breaker: alphabetical by name
                                return s1.getName().compareToIgnoreCase(s2.getName());
                            })

                            .collect(Collectors.toList());

                    if (!eligible.isEmpty()) {
                        Supervisor selected = eligible.get(0);

                        SupervisorAssignment assignment = new SupervisorAssignment();
                        assignment.setSupervisor(selected);
                        assignment.setBlock(block);
                        assignment.setExam(exam);
                        assignment.setSubject(subject);
                        assignment.setDate(date);

                        assignmentRepository.save(assignment);

                        assignedThisShift.add(selected.getId());
                    } else {
                        System.out.println("No eligible supervisor for block " + block.getName() + " on " + date + " " + shift);
                    }
                }

                // After shift is processed, mark all assigned as yesterday's supervisors
                assignedYesterday.addAll(assignedThisShift);
            }
        }
    }

}

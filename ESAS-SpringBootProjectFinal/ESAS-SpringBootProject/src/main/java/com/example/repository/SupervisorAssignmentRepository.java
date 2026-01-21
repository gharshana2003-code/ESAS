package com.example.repository;

import com.example.DTOs.SupervisorAssignmentDTO;
import com.example.DTOs.SupervisorAssignmentResponseDTO;
import com.example.entity.SupervisorAssignment;
import com.example.enums.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface SupervisorAssignmentRepository extends JpaRepository<SupervisorAssignment, Long> {

    @Query("SELECT new com.example.DTOs.SupervisorAssignmentResponseDTO(" +
            "sa.id, s.name, b.name, e.name, subj.name, subj.date, subj.shift) " +
            "FROM SupervisorAssignment sa " +
            "JOIN sa.supervisor s " +
            "JOIN sa.block b " +
            "JOIN sa.exam e " +
            "LEFT JOIN sa.subject subj " +
            "WHERE sa.exam.id = :examId")
    List<SupervisorAssignmentResponseDTO> findByExamId(@Param("examId") Long examId);

    List<SupervisorAssignmentDTO> findByBlockId(Long blockId);

    @Query("SELECT new com.example.DTOs.SupervisorAssignmentResponseDTO(" +
            "sa.id, s.name, b.name, e.name, subj.name, subj.date, subj.shift) " +
            "FROM SupervisorAssignment sa " +
            "JOIN sa.supervisor s " +
            "JOIN sa.block b " +
            "JOIN sa.exam e " +
            "LEFT JOIN sa.subject subj " +
            "WHERE sa.supervisor.id = :supervisorId AND subj.date = :date AND subj.shift = :shift")
    List<SupervisorAssignmentResponseDTO> findBySupervisorIdAndSubjectDateAndSubjectShift(
            @Param("supervisorId") Long supervisorId,
            @Param("date") LocalDate date,
            @Param("shift") Shift shift
    );



    @Query("SELECT new com.example.DTOs.SupervisorAssignmentResponseDTO(" +
            "sa.id, s.name, b.name, e.name, subj.name, subj.date, subj.shift) " +
            "FROM SupervisorAssignment sa " +
            "JOIN sa.supervisor s " +
            "JOIN sa.block b " +
            "JOIN sa.exam e " +
            "LEFT JOIN sa.subject subj " +
            "WHERE sa.exam.id = :examId AND subj.date = :date AND subj.shift = :shift")
    List<SupervisorAssignmentResponseDTO> findByExamIdAndSubjectDateAndSubjectShift(
            @Param("examId") Long examId,
            @Param("date") LocalDate date,
            @Param("shift") Shift shift);

    @Query("SELECT new com.example.DTOs.SupervisorAssignmentResponseDTO(" +
            "sa.id, s.name, b.name, e.name, subj.name, subj.date, subj.shift) " +
            "FROM SupervisorAssignment sa " +
            "JOIN sa.supervisor s " +
            "JOIN sa.block b " +
            "JOIN sa.exam e " +
            "LEFT JOIN sa.subject subj " +
            "WHERE sa.exam.id = :examId AND subj.date = :date")
    List<SupervisorAssignmentResponseDTO> findByExamIdAndSubjectDate(
            @Param("examId") Long examId,
            @Param("date") LocalDate date
    );

    @Query("SELECT new com.example.DTOs.SupervisorAssignmentResponseDTO(" +
            "sa.id, s.name, b.name, e.name, subj.name, subj.date, subj.shift) " +
            "FROM SupervisorAssignment sa " +
            "JOIN sa.supervisor s " +
            "JOIN sa.block b " +
            "JOIN sa.exam e " +
            "LEFT JOIN sa.subject subj " +
            "WHERE b.id = :blockId AND subj.date = :date AND subj.shift = :shift")
    List<SupervisorAssignmentResponseDTO> findDTOByBlockIdAndSubjectDateAndSubjectShift(
            @Param("blockId") Long blockId,
            @Param("date") LocalDate date,
            @Param("shift") Shift shift);



    boolean existsBySupervisorIdAndBlockIdAndExamId(Long supervisorId, Long blockId, Long examId);
}

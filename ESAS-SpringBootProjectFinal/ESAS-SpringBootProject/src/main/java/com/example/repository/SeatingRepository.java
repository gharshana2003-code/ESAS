package com.example.repository;

import com.example.entity.*;
import com.example.enums.Shift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface SeatingRepository extends JpaRepository<Seating,Long> {
    List<Seating> findByExamId(Long examId);
    boolean existsByStudentIdAndExamId(Long studentId, Long examId);
    boolean existsByExamIdAndBlockIdAndSeatRowAndSeatColumn(Long examId, Long blockId, int seatRow, int seatColumn);

    boolean existsByExamIdAndBlockIdAndSeatRowAndSeatColumnAndSubjectId(
            Long examId, Long blockId, int seatRow, int seatColumn, Long subjectId);

    @Transactional
    @Modifying
    @Query("DELETE FROM Seating s WHERE s.exam.id = :examId AND s.subject.id = :subjectId AND s.block.id = :blockId")
    void deleteByExamIdAndSubjectIdAndBlockId(@Param("examId") Long examId, @Param("subjectId") Long subjectId, @Param("blockId") Long blockId);

    boolean existsByExamIdAndSubjectId(Long examId, Long subjectId);

    List<Seating> findByExamIdAndSubjectId(Long examId, Long subjectId);
    boolean existsByStudentIdAndExamIdAndSubjectId(Long studentId, Long examId, Long subjectId);

    boolean existsBySeatingGroupAndStudent(SeatingGroup group, Student student);

    boolean existsBySeatingGroupAndBlockAndSeatRowAndSeatColumn(
            SeatingGroup group, Block block, int seatRow, int seatColumn
    );
    List<Seating> findBySeatingGroup_Id(Long groupId);
    List<Seating> findBySeatNumberAndSeatingGroup_Id(Integer seatNumber, Long seatingGroupId);
    List<Seating> findByStudent_PrnAndSeatingGroup_Id(String prn, Long seatingGroupId);

    List<Seating> findByStudent_RollNoAndSeatingGroup_Id(String rollNo, Long seatingGroupId);
    long countByBlockId(Long blockId);
    long countByBlockIdAndSubject_Shift(Long blockId, Shift shift);
    List<Seating> findBySeatingGroupIn(List<SeatingGroup> groups);



}

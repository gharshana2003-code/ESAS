package com.example.repository;

import com.example.entity.Exam;
import com.example.entity.SeatingGroup;
import com.example.enums.Shift;
import com.example.enums.YearLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SeatingGroupRepository extends JpaRepository<SeatingGroup,Long> {
    Optional<SeatingGroup> findByExamIdAndSubjectIdAndDepartmentIdAndYearLevel(
            Long examId, Long subjectId, Long departmentId, YearLevel yearLevel);

    List<SeatingGroup> findByExamId(Long examId);
    List<SeatingGroup> findBySubject_DateAndSubject_Shift(LocalDate date, Shift shift);


}

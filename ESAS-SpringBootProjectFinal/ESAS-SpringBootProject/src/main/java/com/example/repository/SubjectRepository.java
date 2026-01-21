package com.example.repository;

import com.example.entity.Department;
import com.example.entity.Subject;
import com.example.enums.Shift;
import com.example.enums.YearLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.Year;
import java.util.List;

@Repository
public interface SubjectRepository extends JpaRepository<Subject,Long> {
    List<Subject> findByDepartmentIdAndYearLevel(Long departmentId, YearLevel yearLevel);
    List<Subject> findByNameIn(List<String> subjectNames);
    List<Subject> findByExamIdAndDepartmentIdAndYearLevel(Long examId, Long departmentId, YearLevel yearLevel);

    List<Subject> findByIdIn(List<Long> ids);
    boolean existsByCode(String code);
    boolean existsByCodeAndIdNot(String code, Long id);
    List<Subject> findByExamIdAndDateAndShift(
            Long examId, LocalDate date, Shift shift);

    List<Subject> findByExamIdAndDepartmentIdAndYearLevelAndDateAndShift(
            Long examId,
            Long departmentId,
            YearLevel yearLevel,
            LocalDate date,
            Shift shift
    );
    List<Subject> findByYearLevel(YearLevel yearLevel);


    List<Subject> findByExamIdAndYearLevel(Long examId, YearLevel yearLevel);



}

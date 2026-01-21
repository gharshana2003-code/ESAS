package com.example.repository;

import com.example.entity.*;
import com.example.enums.YearLevel;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Year;
import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student,Long> {
    List<Student> findByDepartmentIdAndYearLevel(Long departmentId, YearLevel yearLevel);

    List<Student> findByDepartmentIdAndYearLevelOrderByRollNo(Long deptId, YearLevel yearLevel);
    Optional<Student> findByPrn(String prn);
    List<Student> findByRollNoAndDepartmentId(String rollNo, Long departmentId);
    List<Student> findByYearLevel(YearLevel yearLevel);
    List<Student> findByRollNoAndDepartmentIdAndYearLevel(String rollNo, Long departmentId, YearLevel yearLevel);
    void deleteByDepartmentIdAndYearLevel(Long departmentId, YearLevel yearLevel);



}

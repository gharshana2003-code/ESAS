package com.example.repository;

import com.example.entity.Department;
import com.example.entity.Subject;
import com.example.entity.Supervisor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupervisorRepository extends JpaRepository<Supervisor,Long> {




}

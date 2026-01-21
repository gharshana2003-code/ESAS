package com.example.repository;

import com.example.entity.Block;
import com.example.entity.Department;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface BlockRepository extends JpaRepository<Block,Long> {
      Optional<Block> findByName(String name);
      List<Block> findByIdInOrderByName(List<Long> ids);



}

package com.example.service;


import com.example.DTOs.BlockDTO;
import com.example.DTOs.BlockSummaryDTO;
import com.example.DTOs.DepartmentDTO;
import com.example.ExceptionHandling.DepartmentNotFoundException;
import com.example.entity.Block;
import com.example.entity.Department;
import com.example.repository.BlockRepository;
import com.example.repository.DepartmentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class DepartmentService {

    private final DepartmentRepository departmentRepository;
    private final BlockRepository blockRepository;
     public DepartmentService(DepartmentRepository departmentRepository,BlockRepository blockRepository){
         this.departmentRepository = departmentRepository;
         this.blockRepository = blockRepository;
     }
    public DepartmentDTO createDepartment(DepartmentDTO dto){
        Department department = new Department();
        department.setName(dto.getName());
        Department saved = departmentRepository.save(department);
        return convertToDTO(saved);
    }

    public List<DepartmentDTO> getAllDepartments(){
        return departmentRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }
    public DepartmentDTO getDepartmentById(Long id)
    {
        Department department = departmentRepository.findById(id)
                .orElseThrow(()-> new DepartmentNotFoundException("Department not found with id "+id));
        return convertToDTO(department);
    }

    public DepartmentDTO updateDepartment(Long id, DepartmentDTO dto){
        Department department = departmentRepository.findById(id)
                .orElseThrow(()-> new DepartmentNotFoundException("Department not found with id "+id));
        department.setName(dto.getName());
        Department updated = departmentRepository.save(department);
        return convertToDTO(updated);
    }

    public void deleteDepartment(Long id){
       Department existingDepartment = departmentRepository.findById(id)
               .orElseThrow(()-> new DepartmentNotFoundException("Department not found with id "+id));
       // breaking relationship
       for(Block block : existingDepartment.getBlocks()){
           block.setDepartment(null);
       }
       departmentRepository.delete(existingDepartment);
    }

    // Manually converting
    private DepartmentDTO convertToDTO(Department department){
        DepartmentDTO dto = new DepartmentDTO();
        dto.setId(department.getId());
        dto.setName(department.getName());

        List<BlockSummaryDTO> blocks = department.getBlocks()

                .stream()
                .map(block -> new BlockSummaryDTO(block.getId(),block.getName()))
                .collect(Collectors.toList());
        dto.setBlocks(blocks);
        return dto;
    }
}

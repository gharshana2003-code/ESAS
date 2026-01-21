package com.example.service;

import com.example.DTOs.BlockDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.Block;
import com.example.entity.Department;
import com.example.entity.Supervisor;
import com.example.repository.BlockRepository;
import com.example.repository.DepartmentRepository;
import com.example.repository.SupervisorRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class BlockService {

    @Autowired
    private BlockRepository blockRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    public List<BlockDTO> getAllBlocks(){
        return blockRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public BlockDTO getBlockById(Long id){
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Block not found with id " + id));
        return mapToDTO(block);
    }

    public BlockDTO createBlock(BlockDTO dto){
        Block block = mapToEntity(dto);
        if(dto.getDepartmentId() != null){
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found"));
            block.setDepartment(department);
        }
        Block saved = blockRepository.save(block);
        return mapToDTO(saved);
    }

    public BlockDTO updateBlock(Long id, BlockDTO dto){
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Block not found with id " + id));
        block.setName(dto.getName());

        if(dto.getDepartmentId() != null){
            Department department = departmentRepository.findById(dto.getDepartmentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Department not found with id " + dto.getDepartmentId()));
            block.setDepartment(department);
        }

        Block updated = blockRepository.save(block);
        return mapToDTO(updated);
    }

    public void deleteBlock(Long id){
        Block block = blockRepository.findById(id)
                .orElseThrow(() -> new DuplicateResourceException("Block not found with id " + id));

        if (block.getSeatings() != null && !block.getSeatings().isEmpty()) {
            throw new DuplicateResourceException("Cannot delete block: it is assigned to existing seatings.");
        }

        blockRepository.delete(block);
    }



    private BlockDTO mapToDTO(Block block){
        BlockDTO dto = new BlockDTO();
        dto.setId(block.getId());
        dto.setName(block.getName());
        if (block.getDepartment() != null){
            dto.setDepartmentId(block.getDepartment().getId());

        }
        return dto;
    }


    private Block mapToEntity(BlockDTO dto){
        Block block = new Block();
        block.setName(dto.getName());
        return block;
    }
}


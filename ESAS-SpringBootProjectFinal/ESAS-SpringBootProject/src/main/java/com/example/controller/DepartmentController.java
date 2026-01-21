package com.example.controller;

import com.example.DTOs.DepartmentDTO;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.Department;
import com.example.repository.DepartmentRepository;
import com.example.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/departments")
public class DepartmentController {

    private final DepartmentService departmentService;

    public DepartmentController(DepartmentService departmentService) {
        this.departmentService = departmentService;
    }

    @PostMapping
    public ResponseEntity<DepartmentDTO> createDepartment(@RequestBody DepartmentDTO departmentDTO){
        DepartmentDTO createdDept = departmentService.createDepartment(departmentDTO);
        return new ResponseEntity<>(createdDept, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DepartmentDTO> getDepartment(@PathVariable Long id){
        DepartmentDTO departmentDTO = departmentService.getDepartmentById(id);
        return departmentDTO != null ?
                new ResponseEntity<>(departmentDTO, HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }
    @GetMapping
    public ResponseEntity<List<DepartmentDTO>> getAllDepartments(){
        List<DepartmentDTO> departments = departmentService.getAllDepartments();
        return new ResponseEntity<>(departments, HttpStatus.OK);
    }
    @PutMapping("/{id}")
    public  ResponseEntity<DepartmentDTO> updateDepartment(@PathVariable Long id, @RequestBody DepartmentDTO departmentDTO){
         DepartmentDTO updated = departmentService.updateDepartment(id,departmentDTO);
         return updated != null ?
                 new ResponseEntity<>(updated, HttpStatus.OK) :
                 new ResponseEntity<>(HttpStatus.NOT_FOUND);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id){
           departmentService.deleteDepartment(id);
           return  new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

}

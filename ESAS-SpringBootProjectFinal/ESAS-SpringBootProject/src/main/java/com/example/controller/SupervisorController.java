package com.example.controller;

import com.example.DTOs.SupervisorAssignmentDTO;
import com.example.DTOs.SupervisorDTO;
import com.example.entity.Supervisor;
import com.example.service.SupervisorService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/supervisors")
public class SupervisorController {
    private final SupervisorService supervisorService;
    public SupervisorController(SupervisorService supervisorService){
        this.supervisorService = supervisorService;
    }
    @PostMapping
    public ResponseEntity<SupervisorDTO> createSupervisor(@RequestBody SupervisorDTO supervisorDTO){
        SupervisorDTO createdSupervisor = supervisorService.createSupervisor(supervisorDTO);
        return new ResponseEntity<>(createdSupervisor, HttpStatus.CREATED);
    }
    @GetMapping("/{id}")
    public ResponseEntity<SupervisorDTO> getSupervisor(@PathVariable Long id){
        SupervisorDTO supervisorDTO = supervisorService.getSupervisorById(id);
        return supervisorDTO != null ?
                new ResponseEntity<>(supervisorDTO,HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @GetMapping
    public ResponseEntity<List<SupervisorDTO>> getAllSupervisors(){
        List<SupervisorDTO> supervisors = supervisorService.getAllSupervisors();
        return new ResponseEntity<>(supervisors,HttpStatus.OK);
    }
    @PutMapping("/{id}")
    public ResponseEntity<SupervisorDTO> updateSupervisor(@PathVariable Long id, @RequestBody SupervisorDTO supervisorDTO){
        SupervisorDTO updated = supervisorService.updateSupervisor(id,supervisorDTO);
        return updated != null ?
                new ResponseEntity<>(updated,HttpStatus.OK) :
                new ResponseEntity<>(HttpStatus.NOT_FOUND);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupervisor(@PathVariable Long id){
         supervisorService.deleteSupervisor(id);
         return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

//    @PostMapping("/assign")
//    public ResponseEntity<String> assignSupervisor(@RequestBody SupervisorAssignmentDTO dto){
//        try{
//            supervisorService.assignSupervisorToBlock(dto);
//            return ResponseEntity.ok("Supervisor assigned successfully");
//        }catch (RuntimeException e){
//            return ResponseEntity.badRequest().body(e.getMessage());
//        }
//    }
}

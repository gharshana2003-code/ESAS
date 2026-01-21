package com.example.controller;

import com.example.DTOs.SeatingRequestDTO;
import com.example.DTOs.SeatingResponseDTO;
import com.example.DTOs.SeatingUpdateDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.entity.Seating;
import com.example.service.SeatingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/seating")
public class SeatingController {
    @Autowired
    private SeatingService seatingService;


    @GetMapping
    public List<SeatingResponseDTO> getAllSeatings(){
        return seatingService.getAllSeatings();
    }
    @GetMapping("/group/{groupId}")
    public ResponseEntity<List<SeatingResponseDTO>> getSeatingByGroup(@PathVariable Long groupId) {
        return ResponseEntity.ok(seatingService.getSeatingByGroup(groupId));
    }


    @PostMapping("/assign")
    public ResponseEntity<List<SeatingResponseDTO>> autoAssignSeating(@RequestBody SeatingRequestDTO dto){
        List<SeatingResponseDTO> assignedSeats = seatingService.autoAssignSeats(dto);
        return ResponseEntity.ok(assignedSeats);
    }

    @DeleteMapping("/group/{id}")
    public ResponseEntity<String> deleteSeating(@PathVariable Long id){
        seatingService.deleteSeatingGroup(id);
        return ResponseEntity.ok("Seating deleted successfully");
    }

    @GetMapping("/exam/{examId}")
    public ResponseEntity<List<SeatingResponseDTO>> getSeatingsByExam(@PathVariable Long examId){
        List<SeatingResponseDTO> seatings = seatingService.getSeatingByExam(examId);
        return ResponseEntity.ok(seatings);
    }
    @PutMapping("/{id}")
    public ResponseEntity<?> updateSeating(
            @PathVariable Long id,
            @RequestBody SeatingUpdateDTO dto) {

        try {
            Seating updated = seatingService.updateSeating(id, dto);
            return ResponseEntity.ok(updated);
        } catch (DuplicateResourceException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e.getMessage());
        }
    }


}

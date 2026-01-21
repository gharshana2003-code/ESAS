package com.example.controller;

import com.example.DTOs.StudentDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.entity.Student;
import com.example.enums.YearLevel;
import com.example.service.StudentService;
import jakarta.validation.Valid;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/students")
@Validated
public class StudentController {
    private final StudentService studentService;
    public StudentController(StudentService studentService){
        this.studentService = studentService;
    }

    @PostMapping
    public ResponseEntity<?> addStudent(@RequestBody StudentDTO dto) {
        try {
            StudentDTO saved = studentService.addStudent(dto);
            return ResponseEntity.ok(saved);
        } catch (DuplicateResourceException | IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(Map.of("error", ex.getMessage()));
        } catch (Exception ex) {
            ex.printStackTrace();
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of("error", "Internal Server Error"));
        }
    }

    @GetMapping
    public ResponseEntity<List<StudentDTO>> getAllStudents(){
        List<StudentDTO> students = studentService.getAllStudent();
        return ResponseEntity.ok(students);
    }
    @GetMapping("/{id}")
    public ResponseEntity<StudentDTO> getStudentById(@PathVariable Long id){
        StudentDTO student = studentService.getStudentById(id);
        return new ResponseEntity<>(student,HttpStatus.OK);
    }
    @GetMapping("/filter")
    public ResponseEntity<List<StudentDTO>> getStudentByDepartmentAndYear(
            @RequestParam(required = false) Long departmentId, @RequestParam(required = false) YearLevel yearLevel
            ){
        List<StudentDTO> students = studentService.getStudentByDepartmentAndYear(departmentId,yearLevel);
        return ResponseEntity.ok(students);
    }
    @GetMapping("/by-subject/{subjectId}")
    public ResponseEntity<List<StudentDTO>> getStudentsBySubject(@PathVariable Long subjectId) {
        return ResponseEntity.ok(studentService.getStudentsBySubject(subjectId));
    }


    @PutMapping("/{id}")
    public ResponseEntity<StudentDTO> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentDTO dto){
        StudentDTO updatedStudent = studentService.updateStudent(id,dto);
        return ResponseEntity.ok(updatedStudent);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id){
        studentService.deleteStudent(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String> deleteStudentsByDepartmentAndYear(
            @RequestParam Long departmentId,
            @RequestParam YearLevel year
    ) {
        try {
            studentService.deleteStudentsByDepartmentAndYear(departmentId, year);
            return ResponseEntity.ok("Students deleted successfully for selected department and year.");
        } catch (DataIntegrityViolationException ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Cannot delete students. Please remove their seating assignments first.");
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("An unexpected error occurred: " + ex.getMessage());
        }
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadExcel(@RequestParam("file")MultipartFile file){
       String message = studentService.saveStudentFromExcel(file);
       return ResponseEntity.ok(message);
    }
}


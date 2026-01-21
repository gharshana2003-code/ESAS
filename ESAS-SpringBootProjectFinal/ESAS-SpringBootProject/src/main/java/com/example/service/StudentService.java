package com.example.service;

import com.example.DTOs.DepartmentDTO;
import com.example.DTOs.StudentDTO;
import com.example.ExceptionHandling.DuplicateResourceException;
import com.example.ExceptionHandling.ResourceNotFoundException;
import com.example.ExceptionHandling.StudentNotFoundException;
import com.example.entity.Department;
import com.example.entity.Student;
import com.example.entity.Subject;
import com.example.enums.YearLevel;
import com.example.repository.DepartmentRepository;
import com.example.repository.StudentRepository;
import com.example.repository.SubjectRepository;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.function.Function;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Service
public class StudentService {

    private final StudentRepository studentRepository;
    public StudentService(StudentRepository studentRepository){
        this.studentRepository = studentRepository;
    }
    @Autowired
    private DepartmentRepository departmentRepository;
@Autowired
private SubjectRepository subjectRepository;
    private static final Pattern PRN_PATTERN = Pattern.compile("\\d{13}");



    public StudentDTO addStudent(StudentDTO dto){
        validateStudentDTO(dto);
        if (dto.getRollNo() == null || !dto.getRollNo().matches("\\d{3}")) {
            throw new DuplicateResourceException("Roll number must be a 3-digit number (e.g. 001)");
        }

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()-> new ResourceNotFoundException("Department not found with id "+dto.getDepartmentId()));
        // check rollNo uniqueness within the department
        List<Student> existing = studentRepository.findByRollNoAndDepartmentIdAndYearLevel(
                dto.getRollNo(), department.getId(), dto.getYearLevel()
        );
        if (!existing.isEmpty()) {
            throw new DuplicateResourceException("Roll number already exists in this year and department");
        }

        // check PRN uniqueness
        Optional<Student> prnExists = studentRepository.findByPrn(dto.getPrn());
        if(prnExists.isPresent()){
            throw new IllegalArgumentException("PRN "+dto.getPrn()+ " already exists." );
        }

        Student student = new Student();
        student.setName(dto.getName());
        student.setPrn(dto.getPrn());
        student.setRollNo(dto.getRollNo());
        student.setYearLevel(dto.getYearLevel());
        student.setDepartment(department);

        Student saved = studentRepository.save(student);
        return toDTO(saved);
    }
    public List<StudentDTO> getAllStudent(){
        List<Student> students = studentRepository.findAll();
        List<StudentDTO> dtos = new ArrayList<>();
        for(Student s : students){
            dtos.add(toDTO(s));
        }
        return dtos;
    }
    public StudentDTO getStudentById(Long id){
        Student student = studentRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Student not found with id "+id));
        return toDTO(student);
    }
    public List<StudentDTO> getStudentByDepartmentAndYear(Long departmentId, YearLevel yearLevel){
         List<Student> students = studentRepository.findByDepartmentIdAndYearLevelOrderByRollNo(departmentId, yearLevel);
         List<StudentDTO> dtos = new ArrayList<>();
         for(Student s : students){
             dtos.add(toDTO(s));
         }
         return dtos;
    }
    public List<StudentDTO> getStudentsBySubject(Long subjectId) {
        Subject subject = subjectRepository.findById(subjectId)
                .orElseThrow(() -> new ResourceNotFoundException("Subject not found with id " + subjectId));

        Long deptId = subject.getDepartment().getId();
        YearLevel yearLevel = subject.getYearLevel();

        // Filter students ONLY from this department and year
        List<Student> students = studentRepository.findByDepartmentIdAndYearLevel(deptId, yearLevel);

        // Double-check: students from this dept and year
        return students.stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    public StudentDTO updateStudent(Long id, StudentDTO dto) {
        validateStudentDTO(dto);
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(()-> new StudentNotFoundException("Student not found with id "+id));

        Department department = departmentRepository.findById(dto.getDepartmentId())
                .orElseThrow(()-> new ResourceNotFoundException("Department not found with id "+dto.getDepartmentId()));
        // check rollNo uniqueness within department excluding current student
        List<Student> existing = studentRepository.findByRollNoAndDepartmentIdAndYearLevel(
                dto.getRollNo(), department.getId(), dto.getYearLevel()
        );
        if (!existing.isEmpty() && existing.stream().anyMatch(s -> !s.getId().equals(id))) {
            throw new IllegalArgumentException("Roll number "+dto.getRollNo()+ " already exists in this year and department");
        }

        // check PRN uniqueness excluding current student
        Optional<Student> prnExists = studentRepository.findByPrn(dto.getPrn());
        if(prnExists.isPresent() && !prnExists.get().getId().equals(id)){
            throw new IllegalArgumentException("PRN "+dto.getPrn()+ " already exists");
        }

        existingStudent.setName(dto.getName());
        existingStudent.setPrn(dto.getPrn());
        existingStudent.setYearLevel(dto.getYearLevel());
        existingStudent.setRollNo(dto.getRollNo());
        existingStudent.setDepartment(department);

        Student updated = studentRepository.save(existingStudent);
        return toDTO(updated);


    }
    public void deleteStudent(Long id){
        if(!studentRepository.existsById(id)){
            throw new ResourceNotFoundException("Student not found");
        }
         studentRepository.deleteById(id);
    }

    //


    public String saveStudentFromExcel(MultipartFile file){
        // for seeing how many students data is extracted from excel file correctly and how many failed..
        StringBuilder errorMessages = new StringBuilder();
        int successCount =0;
        int failCount =0;
        try(Workbook workbook = new XSSFWorkbook(file.getInputStream())){
            Sheet sheet = workbook.getSheetAt(0);
            for(int i=1; i<=sheet.getLastRowNum(); i++){
                Row row = sheet.getRow(i);
                if(row== null) continue;

                try {
                    String name = getCellValueAsString(row,0);
                    String prn = getCellValueAsString(row,1);
                    String rollNoRaw = getCellValueAsString(row,2).trim();
                    String rollNo = String.format("%03d", Integer.parseInt(rollNoRaw));
                    String year = getCellValueAsString(row,3);
                    String deptName = getCellValueAsString(row,4);

                    //Validate mandatory fields
                    if(name.isBlank() || prn.isBlank() || rollNo.isBlank() || year.isBlank() || deptName.isBlank()){
                        throw new IllegalArgumentException("Mandatory fields cannot be blank");
                    }
                    if(!PRN_PATTERN.matcher(prn).matches()){
                        throw new IllegalArgumentException("Invalid PRN format: "+prn);
                    }

                    YearLevel yearLevel;
                    try{
                        yearLevel = YearLevel.valueOf(year.toUpperCase());
                    }catch (IllegalArgumentException e){
                        throw new IllegalArgumentException("Invalid Yearlevel: "+year);
                    }

                    Department department = departmentRepository.findByName(deptName)
                            .orElseThrow(() -> new ResourceNotFoundException("Department not found " + deptName));

                    // Check rollNo uniqueness in department + year
                    List<Student> rollNoExists = studentRepository.findByRollNoAndDepartmentIdAndYearLevel(rollNo, department.getId(), yearLevel);
                    if (!rollNoExists.isEmpty()) {
                        throw new DuplicateResourceException("Duplicate rollNo " + rollNo + " in department " + deptName + " for year " + yearLevel);
                    }


                    Optional<Student> existingStudent = studentRepository.findByPrn(prn);
                    if(existingStudent.isPresent()){
                        failCount++;
                        errorMessages.append("Row ").append(i+1).append(": Duplicate student with PRN Number ").append(prn).append("\n");
                        continue;
                    }

                    Student student = new Student();
                    student.setName(name);
                    student.setPrn(prn);
                    student.setRollNo(rollNo);
                    student.setYearLevel(yearLevel);
                    student.setDepartment(department);

                    studentRepository.save(student);
                    successCount++;
                }catch (Exception e){
                    failCount++;
                    errorMessages.append("Row ").append(i+1).append(": ").append(e.getMessage()).append("\n");
                }

            }

        }catch (IOException e){
            e.printStackTrace();
            return "failed to import students"+e.getMessage();
        }
        return "Import finished. Success: "+successCount +", Failed: "+failCount +
                (failCount > 0 ? "\n Errors: \n"+errorMessages.toString() : "");
    }

    public String deleteStudentsByDepartmentAndYear(Long departmentId, YearLevel yearLevel) {
        Department department = departmentRepository.findById(departmentId)
                .orElseThrow(() -> new DuplicateResourceException("Department not found: "));

        studentRepository.deleteByDepartmentIdAndYearLevel(departmentId, yearLevel);

        return "Students from " + department.getName() + " department and year " + yearLevel + " deleted successfully.";
    }

    private StudentDTO toDTO(Student student){
        StudentDTO dto = new StudentDTO();
        dto.setId(student.getId());
        dto.setName(student.getName());
        dto.setPrn(student.getPrn());
        dto.setRollNo(student.getRollNo());
        dto.setYearLevel(student.getYearLevel());
        dto.setDepartmentId(student.getDepartment().getId());
        return dto;

    }

    private void validateStudentDTO(StudentDTO dto) {
        if (dto.getName() == null || dto.getName().isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank");
        }
        if (dto.getPrn() == null || dto.getPrn().isBlank()) {
            throw new IllegalArgumentException("PRN cannot be blank");
        }
        if (!PRN_PATTERN.matcher(dto.getPrn()).matches()) {
            throw new IllegalArgumentException("Invalid PRN format");
        }
        if (dto.getRollNo() == null || dto.getRollNo().isBlank()) {
            throw new IllegalArgumentException("Roll number cannot be blank");
        }
        if (dto.getDepartmentId() == null) {
            throw new IllegalArgumentException("Department must be specified");
        }
        if (dto.getYearLevel() == null) {
            throw new IllegalArgumentException("Year level must be specified");
        }
    }
    private String getCellValueAsString(Row row, int cellIndex) {
        Cell cell = row.getCell(cellIndex);
        if (cell == null) {
            return "";
        }
        if(cellIndex == 1){
            if(cell.getCellType() == CellType.NUMERIC){
                return new BigDecimal(cell.getNumericCellValue()).toPlainString().trim();
            }
        }
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue().trim();
            case NUMERIC:
                // Check if date formatted (optional)
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                }
                // For numeric values, convert to int string if no decimals, else keep decimal
                double d = cell.getNumericCellValue();
                if (d == (int) d) {
                    return String.valueOf((int) d);
                } else {
                    return String.valueOf(d);
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                // Evaluate the formula and return the result as String
                FormulaEvaluator evaluator = cell.getSheet().getWorkbook().getCreationHelper().createFormulaEvaluator();
                CellValue cellValue = evaluator.evaluate(cell);
                switch (cellValue.getCellType()) {
                    case STRING:
                        return cellValue.getStringValue().trim();
                    case NUMERIC:
                        double val = cellValue.getNumberValue();
                        if (val == (int) val) {
                            return String.valueOf((int) val);
                        } else {
                            return String.valueOf(val);
                        }
                    case BOOLEAN:
                        return String.valueOf(cellValue.getBooleanValue());
                    default:
                        return "";
                }
            case BLANK:
                return "";
            default:
                return "";
        }
    }

}

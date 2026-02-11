package com.dataprocessing.studentdata.controller;

import com.dataprocessing.studentdata.model.Student;
import com.dataprocessing.studentdata.repository.StudentRepository;
import com.dataprocessing.studentdata.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@CrossOrigin(origins = "*")
public class StudentDataController {
    
    @Autowired
    private ExcelGenerationService excelGenerationService;
    
    @Autowired
    private DataProcessingService dataProcessingService;
    
    @Autowired
    private DataUploadService dataUploadService;
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Autowired
    private ReportExportService reportExportService;
    
    // Task (a) - Generate Excel
    @PostMapping("/generate-excel")
    public ResponseEntity<Map<String, String>> generateExcel(@RequestParam int numberOfRecords) {
        try {
            long startTime = System.currentTimeMillis();
            String fileName = excelGenerationService.generateExcelFile(numberOfRecords);
            long endTime = System.currentTimeMillis();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Excel file generated successfully");
            response.put("fileName", fileName);
            response.put("path", excelGenerationService.getExcelStoragePath());
            response.put("recordsGenerated", String.valueOf(numberOfRecords));
            response.put("timeInSeconds", String.valueOf((endTime - startTime) / 1000.0));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // Task (b) - Process Excel to CSV
    @PostMapping("/process-excel-to-csv")
    public ResponseEntity<Map<String, String>> processExcelToCsv(@RequestParam("file") MultipartFile file) {
        try {
            long startTime = System.currentTimeMillis();
            String fileName = dataProcessingService.processExcelToCsv(file);
            long endTime = System.currentTimeMillis();
            
            Map<String, String> response = new HashMap<>();
            response.put("message", "Excel processed to CSV successfully");
            response.put("fileName", fileName);
            response.put("path", dataProcessingService.getCsvStoragePath());
            response.put("timeInSeconds", String.valueOf((endTime - startTime) / 1000.0));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, String> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // Task (c) - Upload CSV to Database
    @PostMapping("/upload-csv")
    public ResponseEntity<Map<String, Object>> uploadCsv(@RequestParam("file") MultipartFile file) {
        try {
            long startTime = System.currentTimeMillis();
            int recordsUploaded = dataUploadService.uploadCsvToDatabase(file);
            long endTime = System.currentTimeMillis();
            
            Map<String, Object> response = new HashMap<>();
            response.put("message", "CSV uploaded to database successfully");
            response.put("recordsUploaded", recordsUploaded);
            response.put("timeInSeconds", (endTime - startTime) / 1000.0);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // Task (d) - Report with pagination, search, filter
    @GetMapping("/students")
    public ResponseEntity<Map<String, Object>> getStudents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String className) {
        
        try {
            Pageable pageable = PageRequest.of(page, size);
            Page<Student> studentPage;
            
            if (studentId != null && className != null && !className.isEmpty()) {
                studentPage = studentRepository.findByStudentIdAndClassName(studentId, className, pageable);
            } else if (studentId != null) {
                studentPage = studentRepository.findByStudentId(studentId, pageable);
            } else if (className != null && !className.isEmpty()) {
                studentPage = studentRepository.findByClassName(className, pageable);
            } else {
                studentPage = studentRepository.findAll(pageable);
            }
            
            Map<String, Object> response = new HashMap<>();
            response.put("students", studentPage.getContent());
            response.put("currentPage", studentPage.getNumber());
            response.put("totalItems", studentPage.getTotalElements());
            response.put("totalPages", studentPage.getTotalPages());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            Map<String, Object> error = new HashMap<>();
            error.put("error", e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
        }
    }
    
    // Export students to Excel
    @GetMapping("/export/excel")
    public ResponseEntity<byte[]> exportToExcel(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String className) {
        
        try {
            List<Student> students = getFilteredStudents(studentId, className);
            byte[] excelData = reportExportService.exportToExcel(students);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_OCTET_STREAM);
            headers.setContentDispositionFormData("attachment", "students_report.xlsx");
            
            return new ResponseEntity<>(excelData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Export students to CSV
    @GetMapping("/export/csv")
    public ResponseEntity<byte[]> exportToCsv(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String className) {
        
        try {
            List<Student> students = getFilteredStudents(studentId, className);
            byte[] csvData = reportExportService.exportToCsv(students);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.parseMediaType("text/csv"));
            headers.setContentDispositionFormData("attachment", "students_report.csv");
            
            return new ResponseEntity<>(csvData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    // Export students to PDF
    @GetMapping("/export/pdf")
    public ResponseEntity<byte[]> exportToPdf(
            @RequestParam(required = false) Long studentId,
            @RequestParam(required = false) String className) {
        
        try {
            List<Student> students = getFilteredStudents(studentId, className);
            byte[] pdfData = reportExportService.exportToPdf(students);
            
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_PDF);
            headers.setContentDispositionFormData("attachment", "students_report.pdf");
            
            return new ResponseEntity<>(pdfData, headers, HttpStatus.OK);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
    
    private List<Student> getFilteredStudents(Long studentId, String className) {
        if (studentId != null && className != null && !className.isEmpty()) {
            return studentRepository.findByStudentIdAndClassName(studentId, className, Pageable.unpaged()).getContent();
        } else if (studentId != null) {
            return studentRepository.findByStudentId(studentId, Pageable.unpaged()).getContent();
        } else if (className != null && !className.isEmpty()) {
            return studentRepository.findByClassName(className, Pageable.unpaged()).getContent();
        } else {
            return studentRepository.findAll();
        }
    }
    
    @GetMapping("/classes")
    public ResponseEntity<String[]> getClasses() {
        return ResponseEntity.ok(new String[]{"Class1", "Class2", "Class3", "Class4", "Class5"});
    }
}

package com.dataprocessing.studentdata.service;

import com.dataprocessing.studentdata.model.Student;
import com.dataprocessing.studentdata.repository.StudentRepository;
import com.opencsv.CSVReader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStreamReader;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataUploadService {
    
    @Autowired
    private StudentRepository studentRepository;
    
    @Transactional
    public int uploadCsvToDatabase(MultipartFile file) {
        try {
            List<Student> students = new ArrayList<>();
            int batchSize = 1000;
            int totalRecords = 0;
            
            try (CSVReader csvReader = new CSVReader(new InputStreamReader(file.getInputStream()))) {
                String[] line;
                boolean isHeader = true;
                
                while ((line = csvReader.readNext()) != null) {
                    if (isHeader) {
                        isHeader = false;
                        continue;
                    }
                    
                    // Parse CSV line
                    Long studentId = Long.parseLong(line[0]);
                    String firstName = line[1];
                    String lastName = line[2];
                    LocalDate dob = LocalDate.parse(line[3]);
                    String className = line[4];
                    Integer score = Integer.parseInt(line[5]) + 5; // Add 5 to score
                    
                    Student student = new Student(studentId, firstName, lastName, dob, className, score);
                    students.add(student);
                    
                    // Batch insert
                    if (students.size() >= batchSize) {
                        studentRepository.saveAll(students);
                        totalRecords += students.size();
                        students.clear();
                        
                        if (totalRecords % 10000 == 0) {
                            System.out.println("Uploaded " + totalRecords + " records...");
                        }
                    }
                }
                
                // Save remaining records
                if (!students.isEmpty()) {
                    studentRepository.saveAll(students);
                    totalRecords += students.size();
                }
            }
            
            System.out.println("Total records uploaded: " + totalRecords);
            return totalRecords;
            
        } catch (Exception e) {
            throw new RuntimeException("Error uploading CSV to database: " + e.getMessage(), e);
        }
    }
}

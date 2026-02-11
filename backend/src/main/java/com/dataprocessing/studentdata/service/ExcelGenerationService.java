package com.dataprocessing.studentdata.service;

import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.streaming.SXSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.FileOutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Random;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class ExcelGenerationService {
    
    @Value("${file.storage.excel-path}")
    private String excelStoragePath;
    
    private static final String[] CLASSES = {"Class1", "Class2", "Class3", "Class4", "Class5"};
    private static final String ALPHABET = "abcdefghijklmnopqrstuvwxyz";
    private static final Random random = new Random();
    
    public String generateExcelFile(int numberOfRecords) {
        try {
            // Create directory if not exists
            File directory = new File(excelStoragePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            String fileName = "students_" + System.currentTimeMillis() + ".xlsx";
            String filePath = excelStoragePath + File.separator + fileName;
            
            // Use SXSSFWorkbook for better memory management with large files
            try (SXSSFWorkbook workbook = new SXSSFWorkbook(100)) {
                Sheet sheet = workbook.createSheet("Students");
                
                // Create header row
                Row headerRow = sheet.createRow(0);
                String[] headers = {"studentId", "firstName", "lastName", "DOB", "class", "score"};
                for (int i = 0; i < headers.length; i++) {
                    Cell cell = headerRow.createCell(i);
                    cell.setCellValue(headers[i]);
                }
                
                // Generate data rows
                for (int i = 1; i <= numberOfRecords; i++) {
                    Row row = sheet.createRow(i);
                    
                    row.createCell(0).setCellValue(i); // studentId
                    row.createCell(1).setCellValue(generateRandomName(3, 8)); // firstName
                    row.createCell(2).setCellValue(generateRandomName(3, 8)); // lastName
                    row.createCell(3).setCellValue(generateRandomDOB().format(DateTimeFormatter.ISO_LOCAL_DATE)); // DOB
                    row.createCell(4).setCellValue(CLASSES[random.nextInt(CLASSES.length)]); // class
                    row.createCell(5).setCellValue(generateRandomScore(55, 75)); // score
                    
                    if (i % 10000 == 0) {
                        System.out.println("Generated " + i + " records...");
                    }
                }
                
                // Write to file
                try (FileOutputStream outputStream = new FileOutputStream(filePath)) {
                    workbook.write(outputStream);
                }
                
                workbook.dispose();
            }
            
            return fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Error generating Excel file: " + e.getMessage(), e);
        }
    }
    
    private String generateRandomName(int minLength, int maxLength) {
        int length = random.nextInt(maxLength - minLength + 1) + minLength;
        StringBuilder name = new StringBuilder();
        for (int i = 0; i < length; i++) {
            name.append(ALPHABET.charAt(random.nextInt(ALPHABET.length())));
        }
        return name.substring(0, 1).toUpperCase() + name.substring(1);
    }
    
    private LocalDate generateRandomDOB() {
        LocalDate start = LocalDate.of(2000, 1, 1);
        LocalDate end = LocalDate.of(2010, 12, 31);
        long startEpochDay = start.toEpochDay();
        long endEpochDay = end.toEpochDay();
        long randomDay = ThreadLocalRandom.current().nextLong(startEpochDay, endEpochDay);
        return LocalDate.ofEpochDay(randomDay);
    }
    
    private int generateRandomScore(int min, int max) {
        return random.nextInt(max - min + 1) + min;
    }
    
    public String getExcelStoragePath() {
        return excelStoragePath;
    }
}

package com.dataprocessing.studentdata.service;

import com.opencsv.CSVWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

@Service
public class DataProcessingService {
    
    @Value("${file.storage.csv-path}")
    private String csvStoragePath;
    
    public String processExcelToCsv(MultipartFile file) {
        try {
            // Create directory if not exists
            File directory = new File(csvStoragePath);
            if (!directory.exists()) {
                directory.mkdirs();
            }
            
            String fileName = "students_" + System.currentTimeMillis() + ".csv";
            String filePath = csvStoragePath + File.separator + fileName;
            
            try (InputStream inputStream = file.getInputStream();
                 Workbook workbook = new XSSFWorkbook(inputStream);
                 FileWriter fileWriter = new FileWriter(filePath);
                 CSVWriter csvWriter = new CSVWriter(fileWriter)) {
                
                Sheet sheet = workbook.getSheetAt(0);
                
                int rowCount = 0;
                for (Row row : sheet) {
                    List<String> rowData = new ArrayList<>();
                    
                    for (int i = 0; i < 6; i++) {
                        Cell cell = row.getCell(i);
                        String cellValue = getCellValueAsString(cell);
                        
                        // Add 10 to score (column index 5)
                        if (i == 5 && rowCount > 0) { // Skip header row
                            try {
                                int score = Integer.parseInt(cellValue);
                                cellValue = String.valueOf(score + 10);
                            } catch (NumberFormatException e) {
                                // Keep original value if not a number
                            }
                        }
                        
                        rowData.add(cellValue);
                    }
                    
                    csvWriter.writeNext(rowData.toArray(new String[0]));
                    rowCount++;
                    
                    if (rowCount % 10000 == 0) {
                        System.out.println("Processed " + rowCount + " records...");
                    }
                }
                
                System.out.println("Total records processed: " + rowCount);
            }
            
            return fileName;
            
        } catch (Exception e) {
            throw new RuntimeException("Error processing Excel to CSV: " + e.getMessage(), e);
        }
    }
    
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getLocalDateTimeCellValue().toLocalDate().toString();
                } else {
                    return String.valueOf((long) cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            default:
                return "";
        }
    }
    
    public String getCsvStoragePath() {
        return csvStoragePath;
    }
}

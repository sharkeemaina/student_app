package com.dataprocessing.studentdata.service;

import com.dataprocessing.studentdata.model.Student;
import com.itextpdf.kernel.pdf.PdfDocument;
import com.itextpdf.kernel.pdf.PdfWriter;
import com.itextpdf.layout.Document;
import com.itextpdf.layout.element.Cell;
import com.itextpdf.layout.element.Paragraph;
import com.itextpdf.layout.element.Table;
import com.opencsv.CSVWriter;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;

import java.io.ByteArrayOutputStream;
import java.io.OutputStreamWriter;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class ReportExportService {
    
    public byte[] exportToExcel(List<Student> students) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             Workbook workbook = new XSSFWorkbook()) {
            
            Sheet sheet = workbook.createSheet("Students");
            
            // Header row
            Row headerRow = sheet.createRow(0);
            String[] headers = {"Student ID", "First Name", "Last Name", "DOB", "Class", "Score"};
            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
            }
            
            // Data rows
            int rowNum = 1;
            for (Student student : students) {
                Row row = sheet.createRow(rowNum++);
                row.createCell(0).setCellValue(student.getStudentId());
                row.createCell(1).setCellValue(student.getFirstName());
                row.createCell(2).setCellValue(student.getLastName());
                row.createCell(3).setCellValue(student.getDob().format(DateTimeFormatter.ISO_LOCAL_DATE));
                row.createCell(4).setCellValue(student.getClassName());
                row.createCell(5).setCellValue(student.getScore());
            }
            
            workbook.write(outputStream);
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            throw new RuntimeException("Error exporting to Excel: " + e.getMessage(), e);
        }
    }
    
    public byte[] exportToCsv(List<Student> students) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
             OutputStreamWriter writer = new OutputStreamWriter(outputStream);
             CSVWriter csvWriter = new CSVWriter(writer)) {
            
            // Header
            String[] header = {"Student ID", "First Name", "Last Name", "DOB", "Class", "Score"};
            csvWriter.writeNext(header);
            
            // Data rows
            for (Student student : students) {
                String[] row = {
                    student.getStudentId().toString(),
                    student.getFirstName(),
                    student.getLastName(),
                    student.getDob().format(DateTimeFormatter.ISO_LOCAL_DATE),
                    student.getClassName(),
                    student.getScore().toString()
                };
                csvWriter.writeNext(row);
            }
            
            csvWriter.flush();
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            throw new RuntimeException("Error exporting to CSV: " + e.getMessage(), e);
        }
    }
    
    public byte[] exportToPdf(List<Student> students) {
        try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
            
            PdfWriter writer = new PdfWriter(outputStream);
            PdfDocument pdf = new PdfDocument(writer);
            Document document = new Document(pdf);
            
            document.add(new Paragraph("Student Report").setBold().setFontSize(18));
            
            // Create table
            Table table = new Table(6);
            
            // Headers
            table.addHeaderCell(new Cell().add(new Paragraph("Student ID")));
            table.addHeaderCell(new Cell().add(new Paragraph("First Name")));
            table.addHeaderCell(new Cell().add(new Paragraph("Last Name")));
            table.addHeaderCell(new Cell().add(new Paragraph("DOB")));
            table.addHeaderCell(new Cell().add(new Paragraph("Class")));
            table.addHeaderCell(new Cell().add(new Paragraph("Score")));
            
            // Data rows
            for (Student student : students) {
                table.addCell(new Cell().add(new Paragraph(student.getStudentId().toString())));
                table.addCell(new Cell().add(new Paragraph(student.getFirstName())));
                table.addCell(new Cell().add(new Paragraph(student.getLastName())));
                table.addCell(new Cell().add(new Paragraph(student.getDob().format(DateTimeFormatter.ISO_LOCAL_DATE))));
                table.addCell(new Cell().add(new Paragraph(student.getClassName())));
                table.addCell(new Cell().add(new Paragraph(student.getScore().toString())));
            }
            
            document.add(table);
            document.close();
            
            return outputStream.toByteArray();
            
        } catch (Exception e) {
            throw new RuntimeException("Error exporting to PDF: " + e.getMessage(), e);
        }
    }
}

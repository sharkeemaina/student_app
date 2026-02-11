import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpClientModule } from '@angular/common/http';
import { StudentService, Student } from './services/student.service';

@Component({
  selector: 'app-root',
  standalone: true,
  imports: [CommonModule, FormsModule, HttpClientModule],
  templateUrl: './app.component.html',
  styleUrls: ['./app.component.css']
})
export class AppComponent {
  title = 'Student Data Processing';
  
  // Task (a) - Excel Generation
  numberOfRecords: number = 1000000;
  generateLoading = false;
  generateMessage = '';
  
  // Task (b) - Excel to CSV
  excelFile: File | null = null;
  processingLoading = false;
  processingMessage = '';
  
  // Task (c) - CSV Upload
  csvFile: File | null = null;
  uploadLoading = false;
  uploadMessage = '';
  
  // Task (d) - Report
  students: Student[] = [];
  currentPage = 0;
  pageSize = 10;
  totalItems = 0;
  totalPages = 0;
  searchStudentId: number | null = null;
  selectedClass: string = '';
  classes: string[] = [];
  reportLoading = false;

  constructor(private studentService: StudentService) {}

  ngOnInit() {
    this.loadClasses();
    this.loadStudents();
  }

  // Task (a) - Generate Excel
  generateExcel() {
    this.generateLoading = true;
    this.generateMessage = 'Generating Excel file...';
    
    this.studentService.generateExcel(this.numberOfRecords).subscribe({
      next: (response) => {
        this.generateMessage = `✓ Success! Generated ${response.recordsGenerated} records in ${response.timeInSeconds}s. File: ${response.fileName} at ${response.path}`;
        this.generateLoading = false;
      },
      error: (error) => {
        this.generateMessage = `✗ Error: ${error.error?.error || error.message}`;
        this.generateLoading = false;
      }
    });
  }

  // Task (b) - Process Excel to CSV
  onExcelFileSelected(event: any) {
    this.excelFile = event.target.files[0];
  }

  processExcelToCsv() {
    if (!this.excelFile) {
      this.processingMessage = '✗ Please select an Excel file';
      return;
    }

    this.processingLoading = true;
    this.processingMessage = 'Processing Excel to CSV...';
    
    this.studentService.processExcelToCsv(this.excelFile).subscribe({
      next: (response) => {
        this.processingMessage = `✓ Success! CSV file created: ${response.fileName} at ${response.path}. Time: ${response.timeInSeconds}s`;
        this.processingLoading = false;
      },
      error: (error) => {
        this.processingMessage = `✗ Error: ${error.error?.error || error.message}`;
        this.processingLoading = false;
      }
    });
  }

  // Task (c) - Upload CSV
  onCsvFileSelected(event: any) {
    this.csvFile = event.target.files[0];
  }

  uploadCsv() {
    if (!this.csvFile) {
      this.uploadMessage = '✗ Please select a CSV file';
      return;
    }

    this.uploadLoading = true;
    this.uploadMessage = 'Uploading CSV to database...';
    
    this.studentService.uploadCsv(this.csvFile).subscribe({
      next: (response) => {
        this.uploadMessage = `✓ Success! Uploaded ${response.recordsUploaded} records in ${response.timeInSeconds}s`;
        this.uploadLoading = false;
        this.loadStudents(); // Refresh the report
      },
      error: (error) => {
        this.uploadMessage = `✗ Error: ${error.error?.error || error.message}`;
        this.uploadLoading = false;
      }
    });
  }

  // Task (d) - Report
  loadClasses() {
    this.studentService.getClasses().subscribe({
      next: (classes) => {
        this.classes = classes;
      },
      error: (error) => {
        console.error('Error loading classes:', error);
      }
    });
  }

  loadStudents() {
    this.reportLoading = true;
    
    this.studentService.getStudents(
      this.currentPage, 
      this.pageSize, 
      this.searchStudentId || undefined,
      this.selectedClass || undefined
    ).subscribe({
      next: (response) => {
        this.students = response.students;
        this.currentPage = response.currentPage;
        this.totalItems = response.totalItems;
        this.totalPages = response.totalPages;
        this.reportLoading = false;
      },
      error: (error) => {
        console.error('Error loading students:', error);
        this.reportLoading = false;
      }
    });
  }

  searchStudents() {
    this.currentPage = 0;
    this.loadStudents();
  }

  clearFilters() {
    this.searchStudentId = null;
    this.selectedClass = '';
    this.currentPage = 0;
    this.loadStudents();
  }

  nextPage() {
    if (this.currentPage < this.totalPages - 1) {
      this.currentPage++;
      this.loadStudents();
    }
  }

  previousPage() {
    if (this.currentPage > 0) {
      this.currentPage--;
      this.loadStudents();
    }
  }

  goToPage(page: number) {
    this.currentPage = page;
    this.loadStudents();
  }

  exportToExcel() {
    this.studentService.exportToExcel(
      this.searchStudentId || undefined,
      this.selectedClass || undefined
    );
  }

  exportToCsv() {
    this.studentService.exportToCsv(
      this.searchStudentId || undefined,
      this.selectedClass || undefined
    );
  }

  exportToPdf() {
    this.studentService.exportToPdf(
      this.searchStudentId || undefined,
      this.selectedClass || undefined
    );
  }

  get pageNumbers(): number[] {
    const pages: number[] = [];
    const maxPagesToShow = 5;
    let startPage = Math.max(0, this.currentPage - 2);
    let endPage = Math.min(this.totalPages - 1, startPage + maxPagesToShow - 1);
    
    if (endPage - startPage < maxPagesToShow - 1) {
      startPage = Math.max(0, endPage - maxPagesToShow + 1);
    }
    
    for (let i = startPage; i <= endPage; i++) {
      pages.push(i);
    }
    return pages;
  }
}

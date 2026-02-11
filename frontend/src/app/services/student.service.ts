import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';

export interface Student {
  id: number;
  studentId: number;
  firstName: string;
  lastName: string;
  dob: string;
  className: string;
  score: number;
}

export interface PageResponse {
  students: Student[];
  currentPage: number;
  totalItems: number;
  totalPages: number;
}

@Injectable({
  providedIn: 'root'
})
export class StudentService {
  private apiUrl = 'http://localhost:8080/api';

  constructor(private http: HttpClient) { }

  generateExcel(numberOfRecords: number): Observable<any> {
    return this.http.post(`${this.apiUrl}/generate-excel?numberOfRecords=${numberOfRecords}`, null);
  }

  processExcelToCsv(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(`${this.apiUrl}/process-excel-to-csv`, formData);
  }

  uploadCsv(file: File): Observable<any> {
    const formData = new FormData();
    formData.append('file', file);
    return this.http.post(`${this.apiUrl}/upload-csv`, formData);
  }

  getStudents(page: number, size: number, studentId?: number, className?: string): Observable<PageResponse> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (studentId) {
      params = params.set('studentId', studentId.toString());
    }
    if (className) {
      params = params.set('className', className);
    }
    
    return this.http.get<PageResponse>(`${this.apiUrl}/students`, { params });
  }

  getClasses(): Observable<string[]> {
    return this.http.get<string[]>(`${this.apiUrl}/classes`);
  }

  exportToExcel(studentId?: number, className?: string): void {
    let params = new HttpParams();
    if (studentId) params = params.set('studentId', studentId.toString());
    if (className) params = params.set('className', className);
    
    window.open(`${this.apiUrl}/export/excel?${params.toString()}`, '_blank');
  }

  exportToCsv(studentId?: number, className?: string): void {
    let params = new HttpParams();
    if (studentId) params = params.set('studentId', studentId.toString());
    if (className) params = params.set('className', className);
    
    window.open(`${this.apiUrl}/export/csv?${params.toString()}`, '_blank');
  }

  exportToPdf(studentId?: number, className?: string): void {
    let params = new HttpParams();
    if (studentId) params = params.set('studentId', studentId.toString());
    if (className) params = params.set('className', className);
    
    window.open(`${this.apiUrl}/export/pdf?${params.toString()}`, '_blank');
  }
}

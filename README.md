# Student Data Processing Application

Full-stack application for generating, processing, and managing student data with Excel/CSV file operations and database integration.

## 🛠️ Tech Stack

### Backend
- **Java 17**
- **Spring Boot 3.4.5**
- **PostgreSQL** - Database
- **Apache POI** - Excel file operations
- **OpenCSV** - CSV file processing
- **iText** - PDF generation

### Frontend
- **Angular 18**
- **TypeScript**
- **RxJS**
- **HttpClient** for API communication

## 📋 Features

### Task (a) - Data Generation
- Generate Excel files with configurable number of student records (up to millions)
- Random data generation for:
  - Student ID (incremental)
  - First Name (3-8 random characters)
  - Last Name (3-8 random characters)
  - Date of Birth (random between 2000-2010)
  - Class (randomly selected from Class1-5)
  - Score (random between 55-75)
- Files stored at: `C:\var\log\applications\API\dataprocessing\` (Windows) or `/var/log/applications/API/dataprocessing/` (Linux)

### Task (b) - Data Processing
- Upload and convert Excel files to CSV format
- Automatically adds +10 to all student scores during conversion
- Processes large files efficiently with batch processing

### Task (c) - Data Upload
- Upload CSV files to PostgreSQL database
- Automatically adds +5 to all student scores before saving
- Batch insert for optimal performance (1000 records per batch)

### Task (d) - Student Report
- **Pagination** - Navigate through records with customizable page size
- **Search** - Find students by Student ID
- **Filter** - Filter by Class (dropdown selection)
- **Export** - Download reports in Excel, CSV, or PDF format

## 🚀 Setup Instructions

### Prerequisites
- Java 17 or higher
- Node.js 18+ and npm
- PostgreSQL 12+
- Maven 3.6+

### Database Setup

1. Install PostgreSQL
2. Create database:
```sql
CREATE DATABASE studentdb;
```

3. Update credentials in `backend/src/main/resources/application.properties`:
```properties
spring.datasource.username=your_username
spring.datasource.password=your_password
```

### Backend Setup

1. Navigate to backend directory:
```bash
cd backend
```

2. Build the project:
```bash
mvn clean install
```

3. Run the application:
```bash
mvn spring-boot:run
```

The backend will start on `http://localhost:8080`

### Frontend Setup

1. Navigate to frontend directory:
```bash
cd frontend
```

2. Install dependencies:
```bash
npm install
```

3. Start the development server:
```bash
npm start
```

The frontend will start on `http://localhost:4200`

## 📁 File Storage Paths

### Windows
- Excel files: `C:\var\log\applications\API\dataprocessing\`
- CSV files: `C:\var\log\applications\API\dataprocessing\`

### Linux/Mac
- Excel files: `/var/log/applications/API/dataprocessing/`
- CSV files: `/var/log/applications/API/dataprocessing/`

**Note**: The application will create these directories automatically if they don't exist.

## 🔌 API Endpoints

### Data Generation
- `POST /api/generate-excel?numberOfRecords={count}` - Generate Excel file

### Data Processing
- `POST /api/process-excel-to-csv` - Convert Excel to CSV (multipart/form-data)

### Data Upload
- `POST /api/upload-csv` - Upload CSV to database (multipart/form-data)

### Report
- `GET /api/students?page={page}&size={size}&studentId={id}&className={class}` - Get paginated students
- `GET /api/export/excel?studentId={id}&className={class}` - Export to Excel
- `GET /api/export/csv?studentId={id}&className={class}` - Export to CSV
- `GET /api/export/pdf?studentId={id}&className={class}` - Export to PDF
- `GET /api/classes` - Get available classes

## 🎯 Usage Flow

1. **Generate Data**: Enter number of records (e.g., 1000000) and click "Generate Excel"
2. **Process Data**: Upload the generated Excel file to convert to CSV
3. **Upload Data**: Upload the CSV file to save data in PostgreSQL
4. **View Report**: Browse, search, filter, and export student records

## ⚡ Performance Notes

- Excel generation uses `SXSSFWorkbook` for memory-efficient streaming
- Database inserts use batch processing (1000 records per batch)
- Hibernate optimizations enabled for bulk operations
- Frontend uses pagination to handle large datasets efficiently

## 🐛 Troubleshooting

### Port Already in Use
If port 8080 or 4200 is already in use:

Backend - Change in `application.properties`:
```properties
server.port=8081
```

Frontend - Change in `angular.json`:
```json
"serve": {
  "options": {
    "port": 4201
  }
}
```

### File Permission Issues
Ensure the application has write permissions to the storage directories:

Windows:
```cmd
mkdir C:\var\log\applications\API\dataprocessing
```

Linux/Mac:
```bash
sudo mkdir -p /var/log/applications/API/dataprocessing
sudo chmod 777 /var/log/applications/API/dataprocessing
```

### Database Connection Issues
- Verify PostgreSQL is running
- Check credentials in `application.properties`
- Ensure database `studentdb` exists

## 📊 Database Schema

```sql
CREATE TABLE students (
    id BIGSERIAL PRIMARY KEY,
    student_id BIGINT NOT NULL UNIQUE,
    first_name VARCHAR(50) NOT NULL,
    last_name VARCHAR(50) NOT NULL,
    dob DATE NOT NULL,
    class_name VARCHAR(20) NOT NULL,
    score INTEGER NOT NULL
);

CREATE INDEX idx_student_id ON students(student_id);
CREATE INDEX idx_class ON students(class_name);
```

## 📝 Score Transformations

- **Excel Generation**: Original score (55-75)
- **CSV Processing**: Excel score + 10
- **Database Upload**: CSV score + 5 = Excel score + 15

Example: If Excel score = 60, then CSV = 70, Database = 75

## 🧪 Testing

### Test Case: Generate 1,000,000 Records

1. Open the application at `http://localhost:4200`
2. In Task (a), enter `1000000`
3. Click "Generate Excel"
4. Wait for completion (typically 30-120 seconds depending on hardware)
5. Verify file creation in the storage directory

### Expected Performance
- 1,000,000 records generation: 30-120 seconds
- Excel to CSV conversion: 20-60 seconds
- Database upload: 40-120 seconds

## 📄 License

This project is for demonstration and evaluation purposes.

## 👥 Author

Full Stack Developer (Java & Angular)

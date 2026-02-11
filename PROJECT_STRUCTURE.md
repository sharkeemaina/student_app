# Project Structure

```
student-data-app/
│
├── README.md                          # Main documentation
├── SUBMISSION.md                      # Submission template with task status
├── .gitignore                        # Git ignore rules
├── docker-compose.yml                # PostgreSQL Docker setup
├── setup-windows.bat                 # Windows setup script
├── setup-linux.sh                    # Linux/Mac setup script
│
├── backend/                          # Spring Boot Backend
│   ├── pom.xml                       # Maven dependencies
│   └── src/
│       └── main/
│           ├── java/com/dataprocessing/studentdata/
│           │   ├── StudentDataApplication.java       # Main application class
│           │   ├── model/
│           │   │   └── Student.java                  # JPA Entity
│           │   ├── repository/
│           │   │   └── StudentRepository.java        # JPA Repository
│           │   ├── service/
│           │   │   ├── ExcelGenerationService.java   # Task (a) - Excel generation
│           │   │   ├── DataProcessingService.java    # Task (b) - Excel to CSV
│           │   │   ├── DataUploadService.java        # Task (c) - CSV to DB
│           │   │   └── ReportExportService.java      # Task (d) - Export services
│           │   └── controller/
│           │       └── StudentDataController.java    # REST API endpoints
│           └── resources/
│               └── application.properties            # Configuration
│
└── frontend/                         # Angular Frontend
    ├── package.json                  # npm dependencies
    ├── angular.json                  # Angular configuration
    ├── tsconfig.json                 # TypeScript configuration
    ├── tsconfig.app.json            # App-specific TypeScript config
    └── src/
        ├── index.html                # Main HTML file
        ├── main.ts                   # Application bootstrap
        ├── styles.css                # Global styles
        └── app/
            ├── app.component.ts      # Main component (logic)
            ├── app.component.html    # Main component (template)
            ├── app.component.css     # Main component (styles)
            └── services/
                └── student.service.ts # API service

```

## File Descriptions

### Root Level

- **README.md**: Complete setup and usage documentation
- **SUBMISSION.md**: Task completion status and performance metrics
- **docker-compose.yml**: PostgreSQL database container setup
- **setup-windows.bat**: Automated setup for Windows
- **setup-linux.sh**: Automated setup for Linux/Mac

### Backend (Spring Boot)

#### Configuration
- **pom.xml**: Maven project dependencies (Spring Boot, PostgreSQL, Apache POI, OpenCSV, iText)
- **application.properties**: Database connection, file paths, server configuration

#### Core Application
- **StudentDataApplication.java**: Spring Boot main class with @SpringBootApplication

#### Model Layer
- **Student.java**: JPA entity representing student table
  - Fields: id, studentId, firstName, lastName, dob, className, score
  - Indexes on studentId and className for performance

#### Repository Layer
- **StudentRepository.java**: JPA repository interface
  - Custom queries for search and filter operations
  - Pagination support

#### Service Layer
- **ExcelGenerationService.java**: Task (a) implementation
  - Generates Excel files with random student data
  - Uses SXSSFWorkbook for memory efficiency
  - Handles up to millions of records

- **DataProcessingService.java**: Task (b) implementation
  - Reads Excel files and converts to CSV
  - Adds +10 to student scores
  - Batch processing for performance

- **DataUploadService.java**: Task (c) implementation
  - Reads CSV files and saves to PostgreSQL
  - Adds +5 to student scores
  - Batch inserts (1000 records per batch)

- **ReportExportService.java**: Task (d) export functionality
  - Exports to Excel, CSV, and PDF formats
  - Applies filters and search criteria

#### Controller Layer
- **StudentDataController.java**: REST API endpoints
  - POST /api/generate-excel - Generate Excel file
  - POST /api/process-excel-to-csv - Convert Excel to CSV
  - POST /api/upload-csv - Upload CSV to database
  - GET /api/students - Get paginated students
  - GET /api/export/{format} - Export reports
  - GET /api/classes - Get class list

### Frontend (Angular)

#### Configuration
- **package.json**: npm dependencies (Angular 18, RxJS, TypeScript)
- **angular.json**: Angular CLI configuration
- **tsconfig.json**: TypeScript compiler options

#### Application Files
- **index.html**: Main HTML template
- **main.ts**: Application bootstrap with HttpClient setup
- **styles.css**: Global application styles

#### Components
- **app.component.ts**: Main component logic
  - Task (a): Excel generation UI and logic
  - Task (b): Excel to CSV upload and processing
  - Task (c): CSV upload to database
  - Task (d): Student report with pagination, search, filter, export

- **app.component.html**: Component template
  - Four sections for each task
  - Responsive forms and tables
  - Loading states and error messages

- **app.component.css**: Component styles
  - Modern, professional design
  - Responsive layout
  - Color-coded buttons and messages

#### Services
- **student.service.ts**: HTTP service for API communication
  - All API endpoint methods
  - Type-safe interfaces for Student and PageResponse
  - Export methods for different formats

## Technology Choices

### Backend
- **Spring Boot 3.4.5**: Latest stable version with Java 17 support
- **Apache POI 5.2.5**: Industry standard for Excel operations
- **OpenCSV 5.9**: Simple and efficient CSV processing
- **iText 7.2.5**: Professional PDF generation
- **PostgreSQL**: Robust, open-source RDBMS

### Frontend
- **Angular 18**: Latest version with standalone components
- **Standalone Components**: Modern Angular architecture (no NgModules)
- **HttpClient**: Built-in HTTP client
- **FormsModule**: Two-way data binding
- **CommonModule**: Essential Angular directives

## Design Patterns

### Backend
- **Repository Pattern**: Data access abstraction
- **Service Layer Pattern**: Business logic separation
- **DTO Pattern**: Data transfer between layers
- **Dependency Injection**: Spring-managed beans

### Frontend
- **Component-based Architecture**: Standalone components
- **Service Pattern**: Centralized API communication
- **Reactive Programming**: RxJS observables
- **One-way Data Flow**: Angular best practices

## Performance Optimizations

### Backend
1. **Streaming**: SXSSFWorkbook for Excel generation
2. **Batch Processing**: 1000 records per database batch
3. **Indexing**: Database indexes on search/filter columns
4. **Connection Pooling**: HikariCP default pool
5. **Hibernate Batch**: Configured batch inserts

### Frontend
1. **Pagination**: Load only required data
2. **Lazy Loading**: Components loaded on demand
3. **HTTP Caching**: Browser cache for exports
4. **Debouncing**: Could be added for search input

## Security Considerations

**Note**: As per requirements, no authentication is implemented.

For production deployment, consider adding:
- JWT authentication
- CORS configuration
- Input validation
- SQL injection prevention (already handled by JPA)
- File upload size limits (configured)
- Rate limiting

## Testing Strategy

### Backend Testing
- Unit tests for services
- Integration tests for repositories
- API endpoint tests
- Performance tests for large datasets

### Frontend Testing
- Component unit tests
- Service tests
- E2E tests for user flows

## Deployment

### Development
- Use provided setup scripts
- Docker for PostgreSQL

### Production
- Package backend as JAR: `mvn clean package`
- Build frontend: `npm run build`
- Deploy to cloud (AWS, Azure, Google Cloud)
- Use managed PostgreSQL service
- Configure environment variables
- Set up reverse proxy (nginx)

## Maintenance

### Adding New Features
1. Add service method in backend
2. Create REST endpoint
3. Add service method in Angular
4. Update UI component

### Database Migrations
- Use Flyway or Liquibase
- Version control schema changes

### Monitoring
- Add Spring Actuator
- Log aggregation (ELK stack)
- Performance monitoring (New Relic, Dynatrace)

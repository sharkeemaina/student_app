# 🚀 QUICK START GUIDE

## Student Data Processing Application

### ⚡ Super Quick Setup (5 Minutes)

#### Option 1: Windows
```cmd
cd student-data-app
setup-windows.bat
```

#### Option 2: Linux/Mac
```bash
cd student-data-app
chmod +x setup-linux.sh
./setup-linux.sh
```

### 📋 Manual Setup (If scripts don't work)

#### 1. Database Setup
```bash
docker-compose up -d
```

#### 2. Backend Setup
```bash
cd backend
mvn clean install
mvn spring-boot:run
```
✅ Backend runs on: http://localhost:8080

#### 3. Frontend Setup (in new terminal)
```bash
cd frontend
npm install
npm start
```
✅ Frontend runs on: http://localhost:4200

### 🎯 How to Use

1. **Open Browser**: http://localhost:4200

2. **Task (a) - Generate Excel**:
   - Enter number of records (e.g., 1000000)
   - Click "Generate Excel"
   - Wait for completion (~1-2 minutes for 1M records)
   - File saved to: `C:\var\log\applications\API\dataprocessing\` (Windows)

3. **Task (b) - Process to CSV**:
   - Click "Select Excel File" and choose the generated file
   - Click "Process to CSV"
   - CSV file created with scores +10

4. **Task (c) - Upload to Database**:
   - Click "Select CSV File" and choose the processed CSV
   - Click "Upload to Database"
   - Data saved to PostgreSQL with scores +5

5. **Task (d) - View Report**:
   - Browse students with pagination
   - Search by Student ID
   - Filter by Class
   - Export to Excel, CSV, or PDF

### 🐛 Common Issues

**Port 8080 already in use**:
- Change port in `backend/src/main/resources/application.properties`
- Change `server.port=8081`

**PostgreSQL connection error**:
```bash
# Check if PostgreSQL is running
docker ps

# Restart if needed
docker-compose down
docker-compose up -d
```

**File permission denied**:
```bash
# Windows (as Administrator)
mkdir C:\var\log\applications\API\dataprocessing

# Linux/Mac
sudo mkdir -p /var/log/applications/API/dataprocessing
sudo chmod 777 /var/log/applications/API/dataprocessing
```

### 📊 Performance Expectations

| Operation | 1M Records | Expected Time |
|-----------|-----------|---------------|
| Generate Excel | 1,000,000 | 60-120 sec |
| Excel to CSV | 1,000,000 | 40-80 sec |
| CSV to DB | 1,000,000 | 80-150 sec |
| Report Load | Any | <1 sec |

### 📞 Need Help?

Check these files:
- `README.md` - Complete documentation
- `PROJECT_STRUCTURE.md` - Architecture details
- `SUBMISSION.md` - Task completion status

### ✅ Verification Checklist

After setup, verify:
- [ ] Backend responds: http://localhost:8080/api/classes
- [ ] Frontend loads: http://localhost:4200
- [ ] Database connected (no errors in backend logs)
- [ ] Storage directory exists
- [ ] Can generate small Excel file (e.g., 100 records)

### 🎓 API Testing (Optional)

Use curl or Postman to test:

```bash
# Get classes
curl http://localhost:8080/api/classes

# Generate Excel (100 records)
curl -X POST http://localhost:8080/api/generate-excel?numberOfRecords=100

# Get students
curl http://localhost:8080/api/students?page=0&size=10
```

---

**Happy Coding! 🚀**

@echo off
echo ========================================
echo Student Data Processing Application
echo Setup Script for Windows
echo ========================================
echo.

echo Step 1: Creating storage directories...
mkdir "C:\var\log\applications\API\dataprocessing" 2>nul
echo Storage directory created/verified.
echo.

echo Step 2: Starting PostgreSQL with Docker...
docker-compose up -d
echo Waiting for PostgreSQL to be ready...
timeout /t 10 /nobreak > nul
echo.

echo Step 3: Building and starting Backend...
cd backend
call mvn clean install
if %errorlevel% neq 0 (
    echo Maven build failed!
    pause
    exit /b %errorlevel%
)
start "Backend Server" cmd /k "mvn spring-boot:run"
echo Backend starting on http://localhost:8080
cd ..
echo.

echo Waiting for backend to initialize...
timeout /t 15 /nobreak > nul
echo.

echo Step 4: Installing and starting Frontend...
cd frontend
call npm install
if %errorlevel% neq 0 (
    echo npm install failed!
    pause
    exit /b %errorlevel%
)
start "Frontend Server" cmd /k "npm start"
echo Frontend starting on http://localhost:4200
cd ..
echo.

echo ========================================
echo Setup Complete!
echo ========================================
echo.
echo Backend: http://localhost:8080
echo Frontend: http://localhost:4200
echo.
echo Press any key to exit...
pause > nul

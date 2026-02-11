#!/bin/bash

echo "========================================"
echo "Student Data Processing Application"
echo "Setup Script for Linux/Mac"
echo "========================================"
echo ""

echo "Step 1: Creating storage directories..."
sudo mkdir -p /var/log/applications/API/dataprocessing
sudo chmod 777 /var/log/applications/API/dataprocessing
echo "Storage directory created/verified."
echo ""

echo "Step 2: Starting PostgreSQL with Docker..."
docker-compose up -d
echo "Waiting for PostgreSQL to be ready..."
sleep 10
echo ""

echo "Step 3: Building and starting Backend..."
cd backend
mvn clean install
if [ $? -ne 0 ]; then
    echo "Maven build failed!"
    exit 1
fi

# Start backend in background
nohup mvn spring-boot:run > backend.log 2>&1 &
BACKEND_PID=$!
echo "Backend starting on http://localhost:8080 (PID: $BACKEND_PID)"
cd ..
echo ""

echo "Waiting for backend to initialize..."
sleep 15
echo ""

echo "Step 4: Installing and starting Frontend..."
cd frontend
npm install
if [ $? -ne 0 ]; then
    echo "npm install failed!"
    exit 1
fi

# Start frontend in background
nohup npm start > frontend.log 2>&1 &
FRONTEND_PID=$!
echo "Frontend starting on http://localhost:4200 (PID: $FRONTEND_PID)"
cd ..
echo ""

echo "========================================"
echo "Setup Complete!"
echo "========================================"
echo ""
echo "Backend: http://localhost:8080 (PID: $BACKEND_PID)"
echo "Frontend: http://localhost:4200 (PID: $FRONTEND_PID)"
echo ""
echo "To stop the servers:"
echo "  kill $BACKEND_PID $FRONTEND_PID"
echo ""
echo "Logs available at:"
echo "  backend/backend.log"
echo "  frontend/frontend.log"
echo ""

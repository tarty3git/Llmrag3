#!/bin/bash
echo "===================================================================="
echo " Starting Software Development Document Environment (SDDE) on Linux "
echo "===================================================================="

# Create log folder
mkdir -p logs

# Start Python Flask RAG Service
echo "Starting Python Flask RAG Service on port 5000..."
python3 rag/app.py > logs/flask.log 2>&1 &
FLASK_PID=$!

# Start Spring Boot App
echo "Starting Spring Boot Web Application on port 8080..."
java -jar target/sdm-1.0.0.jar

# Trap signals and stop Flask when finished
trap "kill $FLASK_PID" EXIT

@echo off
echo ====================================================================
echo  Starting Software Development Document Environment (SDDE) on Windows
echo ====================================================================
echo Starting Python Flask RAG Service...
start /B python -m flask --app rag/app.py run --port 5000 > flask.log 2>&1
echo Starting Spring Boot Web Application...
java -jar target/sdm-1.0.0.jar
pause

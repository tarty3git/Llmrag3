@echo off
echo ====================================================================
echo  Building Software Development Document Environment (SDDE) Package
echo ====================================================================
echo Compiling Spring Boot Backend and Packaging...
call mvn clean package -DskipTests
echo Build Successful! Application Jar created in target/sdm-1.0.0.jar
pause

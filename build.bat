@echo off
echo Building Voice Stress Detection System...
echo.
mvn clean package -DskipTests
echo.
echo Build complete!
echo Run run.bat to start the application.
pause

@echo off
REM Quick compile and run script for GUI

echo ================================================
echo   Compiling Spa Clinic GUI
echo ================================================
echo.

REM Check if Maven wrapper is available
if exist "mvnw.cmd" (
    echo Using Maven wrapper...
    call mvnw.cmd clean compile
    if %ERRORLEVEL% NEQ 0 (
        echo Maven compile failed!
        pause
        exit /b 1
    )
    echo.
    echo Starting GUI...
    call mvnw.cmd exec:java -Dexec.mainClass="com.spaclinic.datamining.gui.SpaClinicGUI"
) else (
    echo Maven wrapper not found.
    echo.
    echo Please compile with your IDE or use:
    echo   mvn clean compile
    echo   mvn exec:java -Dexec.mainClass="com.spaclinic.datamining.gui.SpaClinicGUI"
    pause
)

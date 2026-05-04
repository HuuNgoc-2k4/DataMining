@echo off
REM Build script for SpaClinic Data Mining (without Maven)

echo ================================================
echo   Spa Clinic Data Mining - Manual Build
echo ================================================
echo.

REM Check if Weka jar exists
if not exist "lib\weka.jar" (
    echo ERROR: weka.jar not found in lib\ directory
    echo.
    echo Please download Weka 3.8.6 from:
    echo https://sourceforge.net/projects/weka/files/weka-3-8/3.8.6/
    echo.
    echo Extract weka.jar and place it in: lib\weka.jar
    echo.
    pause
    exit /b 1
)

echo [1/3] Creating output directory...
if not exist "out" mkdir out

echo [2/3] Compiling Java source files...
javac -d out -cp "lib\weka.jar" ^
    src\main\java\com\spaclinic\datamining\utils\*.java ^
    src\main\java\com\spaclinic\datamining\association\*.java ^
    src\main\java\com\spaclinic\datamining\classification\*.java ^
    src\main\java\com\spaclinic\datamining\clustering\*.java ^
    src\main\java\com\spaclinic\datamining\SpaClinicDataMining.java

if %ERRORLEVEL% NEQ 0 (
    echo.
    echo ERROR: Compilation failed!
    pause
    exit /b 1
)

echo [3/3] Build successful!
echo.
echo To run the application:
echo   run.bat
echo.
pause

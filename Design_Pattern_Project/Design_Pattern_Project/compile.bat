@echo off
echo Design Patterns Project - Compilation Script
echo ==========================================

REM Check if Java is available
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 11+ first. See SETUP_INSTRUCTIONS.md
    pause
    exit /b 1
)

echo Java found. Compiling project...
echo.

REM Create output directory
if not exist "classes" mkdir classes

REM Compile all Java files
echo Compiling source files...
javac -d classes SimpleDesignPatternsDemo.java

if %errorlevel% neq 0 (
    echo ERROR: Compilation failed
    pause
    exit /b 1
)

echo.
echo Compilation successful!
echo.
echo To run the application:
echo java -cp classes com.designpatterns.demo.SimpleDesignPatternsDemo
echo.
pause
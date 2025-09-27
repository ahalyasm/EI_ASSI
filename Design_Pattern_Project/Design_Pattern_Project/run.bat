@echo off
echo Design Patterns Project - Run Application
echo ========================================

REM Check if Java is available
java -version >nul 2>&1
if %errorlevel% neq 0 (
    echo ERROR: Java is not installed or not in PATH
    echo Please install Java 11+ first. See SETUP_INSTRUCTIONS.md
    pause
    exit /b 1
)

REM Check if classes directory exists
if not exist "classes" (
    echo ERROR: Project not compiled yet
    echo Please run compile.bat first
    pause
    exit /b 1
)

echo Starting Design Patterns Application...
echo.

REM Run the application
java -cp classes com.designpatterns.demo.SimpleDesignPatternsDemo

echo.
echo Application ended.
pause
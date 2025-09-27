@echo off
REM Build and Run Script for Real-Time Chat Application (Windows)

setlocal enabledelayedexpansion

echo === Real-Time Chat Application Build Script (Windows) ===
echo.

REM Check if Maven is installed
where mvn >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Maven is not installed or not in PATH
    echo [INFO] Please install Maven 3.6 or higher
    pause
    exit /b 1
)

REM Check if Java is installed
where java >nul 2>nul
if %errorlevel% neq 0 (
    echo [ERROR] Java is not installed or not in PATH
    echo [INFO] Please install Java 11 or higher
    pause
    exit /b 1
)

echo [INFO] Checking Java and Maven versions...
java -version
mvn -version
echo.

REM Default options
set BUILD_TYPE=compile
set RUN_TESTS=false
set RUN_APPLICATION=false
set CLEAN_BUILD=false

REM Parse command line arguments
:parse_args
if "%~1"=="" goto end_parse
if "%~1"=="-t" set RUN_TESTS=true
if "%~1"=="--test" set RUN_TESTS=true
if "%~1"=="-r" (
    set RUN_APPLICATION=true
    set BUILD_TYPE=package
)
if "%~1"=="--run" (
    set RUN_APPLICATION=true
    set BUILD_TYPE=package
)
if "%~1"=="-c" set CLEAN_BUILD=true
if "%~1"=="--clean" set CLEAN_BUILD=true
if "%~1"=="-p" set BUILD_TYPE=package
if "%~1"=="--package" set BUILD_TYPE=package
if "%~1"=="-h" goto show_help
if "%~1"=="--help" goto show_help
shift
goto parse_args

:end_parse

REM Step 1: Clean (if requested)
if "%CLEAN_BUILD%"=="true" (
    echo [STEP] Cleaning previous build artifacts
    mvn clean
    if !errorlevel! neq 0 (
        echo [ERROR] Clean failed
        pause
        exit /b 1
    )
    echo.
)

REM Step 2: Compile
echo [STEP] Compiling Java sources
mvn compile
if %errorlevel% neq 0 (
    echo [ERROR] Compilation failed
    pause
    exit /b 1
)
echo.

REM Step 3: Run tests (if requested)
if "%RUN_TESTS%"=="true" (
    echo [STEP] Running unit tests
    mvn test
    if !errorlevel! neq 0 (
        echo [WARN] Some tests failed, but continuing...
    )
    echo.
)

REM Step 4: Package (if requested)
if "%BUILD_TYPE%"=="package" (
    echo [STEP] Creating executable JAR package
    mvn package -DskipTests
    if !errorlevel! neq 0 (
        echo [ERROR] Packaging failed
        pause
        exit /b 1
    )
    
    if exist "target\real-time-chat-application-1.0.0.jar" (
        echo [INFO] Executable JAR created: target\real-time-chat-application-1.0.0.jar
        for %%I in (target\real-time-chat-application-1.0.0.jar) do echo [INFO] JAR size: %%~zI bytes
    ) else (
        echo [ERROR] JAR file not found after packaging
        pause
        exit /b 1
    )
    echo.
)

REM Step 5: Run application (if requested)
if "%RUN_APPLICATION%"=="true" (
    echo [STEP] Starting Chat Application
    echo Press Ctrl+C to stop the application
    echo =================================
    echo.
    
    if exist "target\real-time-chat-application-1.0.0.jar" (
        java -jar target\real-time-chat-application-1.0.0.jar
    ) else (
        echo [INFO] JAR not found, running with Maven exec plugin
        mvn exec:java -Dexec.mainClass="com.chatapp.ChatApplication"
    )
)

echo [STEP] Build completed successfully!
echo.
echo [INFO] To run the application manually:
echo   java -jar target\real-time-chat-application-1.0.0.jar
echo Or:
echo   mvn exec:java -Dexec.mainClass="com.chatapp.ChatApplication"
echo.
echo [INFO] For more options, run: %~n0 --help
goto end

:show_help
echo Usage: %~n0 [OPTIONS]
echo Options:
echo   -t, --test     Run unit tests
echo   -r, --run      Build and run the application
echo   -c, --clean    Clean build (remove target directory)
echo   -p, --package  Create executable JAR package
echo   -h, --help     Show this help message
echo.
echo Examples:
echo   %~n0                    # Compile only
echo   %~n0 --clean --test     # Clean build and run tests
echo   %~n0 --run              # Build and run application
pause
goto end

:end
pause
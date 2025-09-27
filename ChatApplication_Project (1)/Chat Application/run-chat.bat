@echo off
echo ===========================================
echo    Simple Chat Application (Java)
echo    Demonstrating Design Patterns
echo ===========================================
echo.

REM Create compiled directory if it doesn't exist
if not exist "compiled" mkdir compiled

echo Compiling application...
echo.

REM Compile all required classes one by one
echo Compiling models...
javac -cp "src\main\java" -d "compiled" src\main\java\com\chatapp\models\User.java src\main\java\com\chatapp\models\Message.java src\main\java\com\chatapp\models\ChatRoom.java

if errorlevel 1 (
    echo ❌ Failed to compile model classes
    pause
    exit /b 1
)

echo Compiling patterns...
javac -cp "src\main\java" -d "compiled" src\main\java\com\chatapp\patterns\ChatObserver.java src\main\java\com\chatapp\patterns\ChatSubject.java

if errorlevel 1 (
    echo ❌ Failed to compile pattern interfaces
    pause
    exit /b 1
)

javac -cp "src\main\java" -d "compiled" src\main\java\com\chatapp\utils\SimpleMessageHistory.java

if errorlevel 1 (
    echo ❌ Failed to compile utilities
    pause
    exit /b 1
)

javac -cp "src\main\java" -d "compiled" src\main\java\com\chatapp\patterns\ChatRoomManager.java

if errorlevel 1 (
    echo ❌ Failed to compile ChatRoomManager
    pause
    exit /b 1
)

javac -cp "src\main\java" -d "compiled" src\main\java\com\chatapp\SimpleChatRunner.java

if errorlevel 1 (
    echo ❌ Failed to compile SimpleChatRunner
    pause
    exit /b 1
)

echo ✅ Compilation successful!
echo.
echo Starting chat application...
echo.

REM Run the application
java -cp "compiled" com.chatapp.SimpleChatRunner

echo.
echo Chat application ended.
pause
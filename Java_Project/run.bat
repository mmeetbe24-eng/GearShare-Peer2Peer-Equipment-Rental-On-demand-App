@echo off
title GearShare - P2P Equipment Rental Marketplace
color 0b
echo ===============================================================
echo     GEARSHARE: PEER-TO-PEER EQUIPMENT RENTAL SYSTEM
echo        Core Java Enterprise Application (UCS553)
echo ===============================================================
echo.

where mvn >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo [INFO] Apache Maven detected. Compiling and launching via Maven...
    call mvn clean compile exec:java
    goto end
)

where java >nul 2>nul
if %ERRORLEVEL% EQU 0 (
    echo [INFO] Java runtime detected. Compiling and running Main class...
    if not exist "bin" mkdir bin
    javac -d bin -sourcepath src\main\java src\main\java\com\gearshare\Main.java
    java -cp "bin;src\main\resources" com.gearshare.Main
    goto end
)

echo [INFO] Maven/Java not in system PATH.
echo [INFO] To run inside VS Code:
echo        1. Open VS Code
echo        2. File -> Open Folder -> Choose 'Java_Project'
echo        3. Open 'src/main/java/com/gearshare/Main.java'
echo        4. Click the 'Run' button (or press F5)
echo.
echo Opening interactive Web Frontend in your default browser...
start "" "src\main\resources\web\index.html"

:end
pause

@echo off
echo ========================================
echo Employee Management System
echo ========================================

REM Create necessary directories
if not exist "target\classes" mkdir target\classes
if not exist "logs" mkdir logs

REM Set classpath for dependencies
set CLASSPATH=target\classes

REM Download required JAR files if not present
if not exist "lib" mkdir lib

echo Compiling Java files...
javac -cp "lib/*" -d target\classes src\main\java\com\ems\model\*.java
javac -cp "lib/*" -d target\classes src\main\java\com\ems\util\*.java
javac -cp "lib/*" -d target\classes src\main\java\com\ems\dao\*.java
javac -cp "lib/*" -d target\classes src\main\java\com\ems\service\*.java
javac -cp "lib/*" -d target\classes src\main\java\com\ems\app\*.java

if %ERRORLEVEL% NEQ 0 (
    echo Compilation failed! Please install Maven or download required JAR files.
    echo.
    echo To install Maven:
    echo 1. Download from: https://maven.apache.org/download.cgi
    echo 2. Extract to C:\Program Files\Apache\maven
    echo 3. Add C:\Program Files\Apache\maven\bin to your PATH
    echo.
    echo Or download these JAR files to lib\ folder:
    echo - mysql-connector-java-8.0.33.jar
    echo - log4j-core-2.20.0.jar
    echo - log4j-api-2.20.0.jar
    echo - log4j-slf4j-impl-2.20.0.jar
    pause
    exit /b 1
)

echo Compilation successful!
echo.
echo Running Employee Management System...
echo.

java -cp "target\classes;lib/*" com.ems.app.MainApp

pause

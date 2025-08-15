Write-Host "========================================" -ForegroundColor Green
Write-Host "Employee Management System" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green

# Create necessary directories
if (!(Test-Path "target\classes")) { New-Item -ItemType Directory -Path "target\classes" -Force }
if (!(Test-Path "logs")) { New-Item -ItemType Directory -Path "logs" -Force }
if (!(Test-Path "lib")) { New-Item -ItemType Directory -Path "lib" -Force }

Write-Host "Compiling Java files..." -ForegroundColor Yellow

# Compile Java files
try {
    javac -cp "lib/*" -d target\classes src\main\java\com\ems\model\*.java
    javac -cp "lib/*" -d target\classes src\main\java\com\ems\util\*.java
    javac -cp "lib/*" -d target\classes src\main\java\com\ems\dao\*.java
    javac -cp "lib/*" -d target\classes src\main\java\com\ems\service\*.java
    javac -cp "lib/*" -d target\classes src\main\java\com\ems\app\*.java
    
    Write-Host "Compilation successful!" -ForegroundColor Green
    Write-Host ""
    Write-Host "Running Employee Management System..." -ForegroundColor Yellow
    Write-Host ""
    
    java -cp "target\classes;lib/*" com.ems.app.MainApp
}
catch {
    Write-Host "Compilation failed! Please install Maven or download required JAR files." -ForegroundColor Red
    Write-Host ""
    Write-Host "To install Maven:" -ForegroundColor Yellow
    Write-Host "1. Download from: https://maven.apache.org/download.cgi" -ForegroundColor White
    Write-Host "2. Extract to C:\Program Files\Apache\maven" -ForegroundColor White
    Write-Host "3. Add C:\Program Files\Apache\maven\bin to your PATH" -ForegroundColor White
    Write-Host ""
    Write-Host "Or download these JAR files to lib\ folder:" -ForegroundColor Yellow
    Write-Host "- mysql-connector-java-8.0.33.jar" -ForegroundColor White
    Write-Host "- log4j-core-2.20.0.jar" -ForegroundColor White
    Write-Host "- log4j-api-2.20.0.jar" -ForegroundColor White
    Write-Host "- log4j-slf4j-impl-2.20.0.jar" -ForegroundColor White
}

Read-Host "Press Enter to continue"

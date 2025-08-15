Write-Host "========================================" -ForegroundColor Green
Write-Host "Employee Management System Database Setup" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

# Check if MySQL is installed
Write-Host "Checking MySQL installation..." -ForegroundColor Yellow
try {
    $mysqlVersion = mysql --version 2>$null
    if ($mysqlVersion) {
        Write-Host "✓ MySQL is installed: $mysqlVersion" -ForegroundColor Green
    } else {
        Write-Host "✗ MySQL is not installed or not in PATH" -ForegroundColor Red
        Write-Host "Please install MySQL Server first." -ForegroundColor Yellow
        exit 1
    }
} catch {
    Write-Host "✗ MySQL is not installed or not in PATH" -ForegroundColor Red
    Write-Host "Please install MySQL Server first." -ForegroundColor Yellow
    exit 1
}

Write-Host ""
Write-Host "Database Setup Instructions:" -ForegroundColor Cyan
Write-Host "1. You will be prompted for your MySQL root password" -ForegroundColor White
Write-Host "2. The script will create the 'ems_db' database" -ForegroundColor White
Write-Host "3. Tables and sample data will be created" -ForegroundColor White
Write-Host ""

# Prompt for MySQL password
$mysqlPassword = Read-Host "Enter your MySQL root password" -AsSecureString
$mysqlPasswordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($mysqlPassword))

Write-Host ""
Write-Host "Setting up database..." -ForegroundColor Yellow

# Create a temporary file with the password
$tempFile = [System.IO.Path]::GetTempFileName()
"mysql -u root -p$mysqlPasswordPlain" | Out-File -FilePath $tempFile -Encoding ASCII

try {
    # Run the database setup script
    $setupResult = mysql -u root -p$mysqlPasswordPlain < database_setup.sql 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ Database setup completed successfully!" -ForegroundColor Green
        Write-Host ""
        Write-Host "Database Details:" -ForegroundColor Cyan
        Write-Host "- Database Name: ems_db" -ForegroundColor White
        Write-Host "- Tables Created: employees, departments, users, salary_history" -ForegroundColor White
        Write-Host "- Sample Data: 10 employees inserted" -ForegroundColor White
        Write-Host ""
        Write-Host "Next Steps:" -ForegroundColor Cyan
        Write-Host "1. Update database.properties with your MySQL credentials" -ForegroundColor White
        Write-Host "2. Run the application: java -jar target\employee-management-system-1.0.0.jar" -ForegroundColor White
    } else {
        Write-Host "✗ Database setup failed!" -ForegroundColor Red
        Write-Host "Error: $setupResult" -ForegroundColor Red
        Write-Host ""
        Write-Host "Troubleshooting:" -ForegroundColor Yellow
        Write-Host "1. Check if MySQL service is running" -ForegroundColor White
        Write-Host "2. Verify your root password is correct" -ForegroundColor White
        Write-Host "3. Ensure you have privileges to create databases" -ForegroundColor White
    }
} catch {
    Write-Host "✗ Database setup failed with exception!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
} finally {
    # Clean up temporary file
    if (Test-Path $tempFile) {
        Remove-Item $tempFile -Force
    }
}

Write-Host ""
Write-Host "Press any key to continue..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

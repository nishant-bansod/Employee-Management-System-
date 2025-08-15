Write-Host "========================================" -ForegroundColor Green
Write-Host "MySQL Connection Test" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Green
Write-Host ""

Write-Host "This script will test your MySQL connection." -ForegroundColor Yellow
Write-Host "You will be prompted for your MySQL root password." -ForegroundColor Yellow
Write-Host ""
Write-Host "Common MySQL passwords to try:" -ForegroundColor Cyan
Write-Host "1. Empty password (just press Enter)" -ForegroundColor White
Write-Host "2. 'root'" -ForegroundColor White
Write-Host "3. 'password'" -ForegroundColor White
Write-Host "4. The password you set during MySQL installation" -ForegroundColor White
Write-Host ""

$mysqlPassword = Read-Host "Enter your MySQL root password" -AsSecureString
$mysqlPasswordPlain = [Runtime.InteropServices.Marshal]::PtrToStringAuto([Runtime.InteropServices.Marshal]::SecureStringToBSTR($mysqlPassword))

Write-Host ""
Write-Host "Testing MySQL connection..." -ForegroundColor Yellow

try {
    # Test connection with a simple query
    $testResult = mysql -u root -p$mysqlPasswordPlain -e "SELECT 'Connection successful!' as status;" 2>&1
    
    if ($LASTEXITCODE -eq 0) {
        Write-Host "✓ MySQL connection successful!" -ForegroundColor Green
        Write-Host "You can now run the database setup script." -ForegroundColor Green
        Write-Host ""
        Write-Host "Next step: Run .\setup_database.ps1" -ForegroundColor Cyan
    } else {
        Write-Host "✗ MySQL connection failed!" -ForegroundColor Red
        Write-Host "Error: $testResult" -ForegroundColor Red
        Write-Host ""
        Write-Host "Possible solutions:" -ForegroundColor Yellow
        Write-Host "1. Try a different password" -ForegroundColor White
        Write-Host "2. Check if MySQL service is running" -ForegroundColor White
        Write-Host "3. Reset MySQL root password" -ForegroundColor White
    }
} catch {
    Write-Host "✗ Connection test failed with exception!" -ForegroundColor Red
    Write-Host "Error: $($_.Exception.Message)" -ForegroundColor Red
}

Write-Host ""
Write-Host "Press any key to continue..." -ForegroundColor Gray
$null = $Host.UI.RawUI.ReadKey("NoEcho,IncludeKeyDown")

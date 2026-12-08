$mysqld = 'C:\Program Files\MySQL\MySQL Server 8.4\bin\mysqld.exe'
$dataDir = 'D:\mysql-data'
Write-Host "Starting MySQL 8.4 on port 3306 (datadir=$dataDir)..." -ForegroundColor Green
& $mysqld --datadir="$dataDir" --port=3306 --console

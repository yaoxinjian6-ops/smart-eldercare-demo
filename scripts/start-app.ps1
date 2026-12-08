$env:JAVA_HOME = 'C:\Program Files\Eclipse Adoptium\jdk-17.0.21.10002-hotspot'
$env:Path = "$env:JAVA_HOME\bin;D:\maven\apache-maven-3.9.9\bin;$env:Path"
Set-Location 'D:\Projects\smart-eldercare-demo'
Write-Host "Starting Smart Eldercare Demo (Spring Boot 3 + MyBatis)..." -ForegroundColor Green
mvn spring-boot:run

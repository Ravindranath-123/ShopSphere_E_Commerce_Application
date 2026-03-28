$ErrorActionPreference = "Stop"
$baseDir = "c:\Users\b.abhinav\ShopSphere - Copy"
$logDir = "$baseDir\logs"
if (-Not (Test-Path $logDir)) { New-Item -ItemType Directory -Path $logDir | Out-Null }
$mvnw = "$baseDir\auth-service\mvnw.cmd"

function Wait-ForPort($port, $maxAttempts=60) {
    Write-Host "Waiting for port $port to open..."
    for ($i=1; $i -le $maxAttempts; $i++) {
        $conn = Test-NetConnection -ComputerName localhost -Port $port -WarningAction SilentlyContinue
        if ($conn.TcpTestSucceeded) {
            Write-Host "Port $port is open!"
            return $true
        }
        Start-Sleep -Seconds 2
    }
    Write-Warning "Timeout waiting for port $port"
    return $false
}

function Start-Microservice($name, $waitForPort) {
    Write-Host "Starting $name ..."
    $workDir = "$baseDir\$name"
    Start-Process -FilePath cmd.exe -ArgumentList "/c `"$mvnw`" spring-boot:run > `"$logDir\$name.log`" 2>&1" -WorkingDirectory $workDir -WindowStyle Hidden
    if ($waitForPort -gt 0) {
        Wait-ForPort $waitForPort
    }
}

# 1. Config Server
Start-Microservice "config-server" 8888

# 2. Eureka Server
Start-Microservice "eureka-service" 8761

# 3. Other Core Services (No strict wait between each other)
$coreServices = @("api-gateway", "auth-service", "catalog-service", "order-service", "admin-service")
foreach ($svc in $coreServices) {
    Start-Microservice $svc 0
    Start-Sleep -Seconds 5
}

Write-Host "All services have been instructed to start. Monitor the $logDir directory for detailed logs."

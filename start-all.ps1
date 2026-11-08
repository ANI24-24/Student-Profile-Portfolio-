# ------------------------------------------------------------------
# Starts the four microservices and the React app, each in its own
# PowerShell window, so you can see five servers running at once.
#
#   .\start-all.ps1                         User Service uses MySQL
#   .\start-all.ps1 -MySqlPassword secret   pass your MySQL password
#   .\start-all.ps1 -UserServiceOnH2        no MySQL? use H2 instead
#
# Needs: JDK 17 or newer, Maven (mvn) on PATH, Node.js 18 or newer.
# No Maven on PATH? Use the "All microservices" run configuration in
# IntelliJ instead (see README.md).
# If Windows blocks the script, run this once in the same window:
#   Set-ExecutionPolicy -Scope Process -ExecutionPolicy Bypass
# ------------------------------------------------------------------
param(
    [string]$MySqlPassword = "",
    [switch]$UserServiceOnH2
)

$root = Split-Path -Parent $MyInvocation.MyCommand.Path

if (-not (Get-Command mvn -ErrorAction SilentlyContinue)) {
    Write-Host "Maven (mvn) isn't on your PATH." -ForegroundColor Yellow
    Write-Host "Start the services from IntelliJ with the 'All microservices' run configuration, then run 'npm run dev' in the frontend folder."
    exit 1
}
if (-not (Get-Command npm -ErrorAction SilentlyContinue)) {
    Write-Host "Node.js (npm) isn't installed. Get it from https://nodejs.org and run this script again." -ForegroundColor Yellow
    exit 1
}

$services = @(
    @{ Name = "student-service"; Port = 8081 },
    @{ Name = "user-service";    Port = 8082 },
    @{ Name = "project-service"; Port = 8083 },
    @{ Name = "message-service"; Port = 8084 }
)

foreach ($service in $services) {
    $dir = Join-Path $root $service.Name
    $title = "$($service.Name) - port $($service.Port)"
    $run = "mvn spring-boot:run"

    if ($service.Name -eq "user-service") {
        if ($UserServiceOnH2) {
            $run = "mvn spring-boot:run '-Dspring-boot.run.profiles=h2'"
        } elseif ($MySqlPassword -ne "") {
            $run = "`$env:MYSQL_PASSWORD='$MySqlPassword'; mvn spring-boot:run"
        }
    }

    Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='$title'; Set-Location '$dir'; $run"
    Write-Host "Starting $title"
}

$frontend = Join-Path $root "frontend"
Start-Process powershell -ArgumentList "-NoExit", "-Command", "`$host.UI.RawUI.WindowTitle='frontend - port 5173'; Set-Location '$frontend'; if (-not (Test-Path node_modules)) { npm install }; npm run dev"
Write-Host "Starting frontend - port 5173"

Write-Host ""
Write-Host "Five windows are opening. The services take 10 to 30 seconds to start." -ForegroundColor Green
Write-Host "Then open http://localhost:5173 and check the System page."
Write-Host "To stop everything, close the five windows."

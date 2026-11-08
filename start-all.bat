@echo off
rem ------------------------------------------------------------------
rem Starts the four microservices and the React app in separate windows.
rem Needs JDK 17+, Maven (mvn) on PATH and Node.js.
rem No MySQL? Run:  start-all.bat h2
rem ------------------------------------------------------------------
cd /d "%~dp0"

where mvn >nul 2>nul
if errorlevel 1 (
  echo Maven ^(mvn^) isn't on your PATH. Start the services from IntelliJ instead - see README.md.
  exit /b 1
)

set USER_PROFILE_ARG=
if /i "%1"=="h2" set USER_PROFILE_ARG=-Dspring-boot.run.profiles=h2

start "student-service - port 8081" cmd /k "cd /d student-service && mvn spring-boot:run"
start "user-service - port 8082"    cmd /k "cd /d user-service && mvn spring-boot:run %USER_PROFILE_ARG%"
start "project-service - port 8083" cmd /k "cd /d project-service && mvn spring-boot:run"
start "message-service - port 8084" cmd /k "cd /d message-service && mvn spring-boot:run"
start "frontend - port 5173"        cmd /k "cd /d frontend && (if not exist node_modules npm install) && npm run dev"

echo.
echo Five windows are opening. Give the services 10 to 30 seconds,
echo then open http://localhost:5173 and check the System page.

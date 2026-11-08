# ------------------------------------------------------------------
# Calls every microservice from PowerShell (same style as the SkillHub
# Invoke-RestMethod tests) and prints what each one answers.
# Start all four services first, then run:  .\api-tests\test-apis.ps1
# ------------------------------------------------------------------

$key = "spp_web_8f3c91d2a7b64e05"
$headers = @{ "X-API-KEY" = $key }

function Show($label, $script) {
    Write-Host ""
    Write-Host "== $label" -ForegroundColor Cyan
    try {
        $result = & $script
        $result | ConvertTo-Json -Depth 5
    } catch {
        $status = $_.Exception.Response.StatusCode.value__
        Write-Host "HTTP $status" -ForegroundColor Yellow
        if ($_.ErrorDetails.Message) { Write-Host $_.ErrorDetails.Message }
    }
}

# 1. Four servers, four ports (health is public - no key)
foreach ($port in 8081, 8082, 8083, 8084) {
    Show "Health of the service on port $port" {
        Invoke-RestMethod -Uri "http://localhost:$port/api/health" | Select-Object service, port, status
    }
}

# 2. API key check
Show "GET /api/students WITHOUT a key (expect 401)" {
    Invoke-RestMethod -Uri "http://localhost:8081/api/students"
}
Show "GET /api/students with a WRONG key (expect 401)" {
    Invoke-RestMethod -Uri "http://localhost:8081/api/students" -Headers @{ "X-API-KEY" = "wrong-key" }
}
Show "GET /api/students with the right key" {
    Invoke-RestMethod -Uri "http://localhost:8081/api/students" -Headers $headers | Select-Object id, name, department, cgpa
}

# 3. Service-to-service: student-service (8081) asks project-service (8083)
Show "Portfolio summary of student 1 (8081 calls 8083)" {
    Invoke-RestMethod -Uri "http://localhost:8081/api/students/1/portfolio" -Headers $headers |
        Select-Object name, academicStanding, totalProjects, completedProjects, profileCompleteness, projectServiceAvailable
}

# 4. User Service - register and login (passwords are BCrypt hashes in MySQL)
$register = @{ name = "Test User"; email = "test.user@example.com"; password = "TestPass123" } | ConvertTo-Json
Show "Register a user (409 if you run this script twice)" {
    Invoke-RestMethod -Uri "http://localhost:8082/api/users" -Method Post -ContentType "application/json" -Headers $headers -Body $register
}
$login = @{ email = "anirudh@example.com"; password = "Portfolio@2026" } | ConvertTo-Json
Show "Login with the right password" {
    Invoke-RestMethod -Uri "http://localhost:8082/api/users/login" -Method Post -ContentType "application/json" -Headers $headers -Body $login
}
$badLogin = @{ email = "anirudh@example.com"; password = "wrong" } | ConvertTo-Json
Show "Login with a wrong password (expect 401)" {
    Invoke-RestMethod -Uri "http://localhost:8082/api/users/login" -Method Post -ContentType "application/json" -Headers $headers -Body $badLogin
}

# 5. Project Service business rules
Show "Feature a PLANNED project (expect 400, BR4)" {
    Invoke-RestMethod -Uri "http://localhost:8083/api/projects/4/feature" -Method Put -Headers $headers
}
Show "Bulk delete with the web key (expect 403, internal key only)" {
    Invoke-RestMethod -Uri "http://localhost:8083/api/projects?studentId=999" -Method Delete -Headers $headers
}

# 6. Message Service
$message = @{ studentId = 1; senderName = "PowerShell"; senderEmail = "ps@example.com"; subject = "Test"; body = "Hello from PowerShell" } | ConvertTo-Json
Show "Send a contact message" {
    Invoke-RestMethod -Uri "http://localhost:8084/api/messages" -Method Post -ContentType "application/json" -Headers $headers -Body $message
}
Show "Inbox stats for student 1" {
    Invoke-RestMethod -Uri "http://localhost:8084/api/messages/stats?studentId=1" -Headers $headers
}

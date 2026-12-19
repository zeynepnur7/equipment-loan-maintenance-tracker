$ErrorActionPreference = "Stop"
$healthy = $false

Write-Host "Starting deployment smoke tests..."

for ($attempt = 1; $attempt -le 15; $attempt++) {
    try {
        $response = Invoke-RestMethod `
            -Uri "http://127.0.0.1:8080/actuator/health" `
            -TimeoutSec 5

        if ($response.status -eq "UP") {
            $healthy = $true
            break
        }
    }
    catch {
        Write-Host "Waiting for backend (attempt $attempt)..."
    }

    Start-Sleep -Seconds 3
}

if (-not $healthy) {
    throw "FAIL: Backend health check failed."
}

Write-Host "PASS: Backend health status is UP" -ForegroundColor Green

$result = docker compose exec -T postgres psql `
    -U tracker -d equipment_tracker -tA `
    -c "SELECT count(*) FROM information_schema.tables WHERE table_schema = 'public' AND table_name IN ('equipment', 'loans', 'maintenance_records', 'waiting_requests', 'flyway_schema_history');"

if ($LASTEXITCODE -ne 0 -or "$result".Trim() -ne "5") {
    throw "FAIL: Database schema verification failed."
}

Write-Host "PASS: All five required database tables exist" -ForegroundColor Green
Write-Host "SMOKE TESTS PASSED" -ForegroundColor Green
# PowerShell Test Script for Content Services via API Gateway
# This script tests content-generator-testing and content-viewer-testing through API Gateway endpoints

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Testing Content Services via API Gateway" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

$baseUrl = "http://localhost:8080"
$testUser = "testuser_$(Get-Random -Maximum 9999)"
$testPassword = "Test123!"
$testEmail = "test_$(Get-Random -Maximum 9999)@example.com"

# Step 1: Register a test user
Write-Host "[1] Registering test user: $testUser" -ForegroundColor Yellow
try {
    $registerBody = @{
        username = $testUser
        password = $testPassword
        email = $testEmail
    } | ConvertTo-Json

    $registerResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/register" `
        -Method Post `
        -ContentType "application/json" `
        -Body $registerBody `
        -ErrorAction Stop

    Write-Host "✓ Registration successful!" -ForegroundColor Green
    Write-Host "  User: $($registerResponse.username)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Registration failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $reader = [System.IO.StreamReader]::new($_.Exception.Response.GetResponseStream())
        $errorBody = $reader.ReadToEnd()
        Write-Host "  Error details: $errorBody" -ForegroundColor Red
    }
}

Write-Host ""

# Step 2: Login to get JWT token
Write-Host "[2] Logging in to get JWT token..." -ForegroundColor Yellow
try {
    $loginBody = @{
        identifier = $testUser
        password = $testPassword
    } | ConvertTo-Json

    $loginResponse = Invoke-RestMethod -Uri "$baseUrl/api/auth/login" `
        -Method Post `
        -ContentType "application/json" `
        -Body $loginBody `
        -ErrorAction Stop

    $token = $loginResponse.token
    $userId = $loginResponse.userId

    Write-Host "✓ Login successful!" -ForegroundColor Green
    Write-Host "  Token: $($token.Substring(0, [Math]::Min(20, $token.Length)))..." -ForegroundColor Gray
    Write-Host "  UserId: $userId" -ForegroundColor Gray
} catch {
    Write-Host "✗ Login failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host ""

# Prepare headers with JWT token
$headers = @{
    "Authorization" = "Bearer $token"
    "Content-Type" = "application/json"
}

# Step 3: Test Feed Service - Get Feed
Write-Host "[3] Testing Feed Service - GET /feed" -ForegroundColor Yellow
try {
    $feedUrl = "$baseUrl/feed?userId=$testUser" + "&count=5"
    $feedResponse = Invoke-RestMethod -Uri $feedUrl `
        -Method Get `
        -Headers $headers `
        -ErrorAction Stop

    Write-Host "✓ Feed retrieval successful!" -ForegroundColor Green
    Write-Host "  Reels count: $($feedResponse.Count)" -ForegroundColor Gray

    if ($feedResponse.Count -gt 0) {
        Write-Host "  First reel:" -ForegroundColor Gray
        Write-Host "    ID: $($feedResponse[0].id)" -ForegroundColor Gray
        Write-Host "    Title: $($feedResponse[0].title)" -ForegroundColor Gray
    }
} catch {
    Write-Host "✗ Feed retrieval failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  Status Code: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""

# Step 4: Test Feed Service - Get Recommendations
Write-Host "[4] Testing Feed Service - GET /recommend" -ForegroundColor Yellow
try {
    $recommendUrl = "$baseUrl/recommend?userId=$testUser" + "&count=5"
    $recommendResponse = Invoke-RestMethod -Uri $recommendUrl `
        -Method Get `
        -Headers $headers `
        -ErrorAction Stop

    Write-Host "✓ Recommendations retrieval successful!" -ForegroundColor Green
    Write-Host "  Reels count: $($recommendResponse.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Recommendations retrieval failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  Status Code: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""

# Step 5: Test Feed Service - Post Interaction
Write-Host "[5] Testing Feed Service - POST /interaction" -ForegroundColor Yellow
try {
    $interactionBody = @{
        userId = $testUser
        reelId = "test-reel-$(Get-Random -Maximum 1000)"
        type = "LIKE"
        value = 1
        timestamp = (Get-Date).ToUniversalTime().ToString("yyyy-MM-ddTHH:mm:ssZ")
    } | ConvertTo-Json

    $interactionResponse = Invoke-RestMethod -Uri "$baseUrl/interaction" `
        -Method Post `
        -Headers $headers `
        -Body $interactionBody `
        -ErrorAction Stop

    Write-Host "✓ Interaction posted successfully!" -ForegroundColor Green
} catch {
    Write-Host "✗ Interaction posting failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  Status Code: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""

# Step 6: Test Media Service - Get Reels by Creator
Write-Host "[6] Testing Media Service - GET /media/reels/creator/{creatorId}" -ForegroundColor Yellow
try {
    $creatorReelsResponse = Invoke-RestMethod -Uri "$baseUrl/media/reels/creator/$testUser" `
        -Method Get `
        -Headers $headers `
        -ErrorAction Stop

    Write-Host "✓ Creator reels retrieval successful!" -ForegroundColor Green
    Write-Host "  Reels count: $($creatorReelsResponse.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Creator reels retrieval failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  Status Code: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""

# Step 7: Test Media Service - Search Reels
Write-Host "[7] Testing Media Service - GET /media/reels/search" -ForegroundColor Yellow
try {
    $searchUrl = "$baseUrl/media/reels/search?query=test"
    $searchResponse = Invoke-RestMethod -Uri $searchUrl `
        -Method Get `
        -Headers $headers `
        -ErrorAction Stop

    Write-Host "✓ Search successful!" -ForegroundColor Green
    Write-Host "  Reels count: $($searchResponse.Count)" -ForegroundColor Gray
} catch {
    Write-Host "✗ Search failed: $($_.Exception.Message)" -ForegroundColor Red
    if ($_.Exception.Response) {
        $statusCode = $_.Exception.Response.StatusCode.value__
        Write-Host "  Status Code: $statusCode" -ForegroundColor Red
    }
}

Write-Host ""

# Step 8: Test Content Generator (if sample file exists)
Write-Host "[8] Testing Content Generator - POST /media/reels (multipart upload)" -ForegroundColor Yellow
Write-Host "  Note: Requires a video file to test. Checking for sample files..." -ForegroundColor Gray

# Check for sample video files
$samplePaths = @(
    "C:\Users\srika\Desktop\sample.mp4",
    "C:\Users\srika\Videos\sample.mp4",
    "$PSScriptRoot\sample.mp4"
)

$sampleFile = $null
foreach ($path in $samplePaths) {
    if (Test-Path $path) {
        $sampleFile = $path
        break
    }
}

if ($sampleFile) {
    Write-Host "  Found sample file: $sampleFile" -ForegroundColor Gray
    try {
        # Create multipart form data
        $boundary = [System.Guid]::NewGuid().ToString()
        $LF = "`r`n"

        $fileContent = [System.IO.File]::ReadAllBytes($sampleFile)
        $fileName = [System.IO.Path]::GetFileName($sampleFile)

        $bodyLines = (
            "--$boundary",
            "Content-Disposition: form-data; name=`"file`"; filename=`"$fileName`"",
            "Content-Type: video/mp4$LF",
            [System.Text.Encoding]::GetEncoding("iso-8859-1").GetString($fileContent),
            "--$boundary",
            "Content-Disposition: form-data; name=`"creatorId`"$LF",
            $testUser,
            "--$boundary",
            "Content-Disposition: form-data; name=`"title`"$LF",
            "Test Video from PowerShell",
            "--$boundary",
            "Content-Disposition: form-data; name=`"description`"$LF",
            "This is a test video uploaded through API Gateway",
            "--$boundary--$LF"
        ) -join $LF

        $uploadResponse = Invoke-RestMethod -Uri "$baseUrl/media/reels" `
            -Method Post `
            -Headers @{
                "Authorization" = "Bearer $token"
                "Content-Type" = "multipart/form-data; boundary=$boundary"
            } `
            -Body $bodyLines `
            -ErrorAction Stop

        Write-Host "✓ Video upload successful!" -ForegroundColor Green
        Write-Host "  Reel ID: $($uploadResponse.id)" -ForegroundColor Gray
        Write-Host "  Media URL: $($uploadResponse.mediaUrl)" -ForegroundColor Gray
    } catch {
        Write-Host "✗ Video upload failed: $($_.Exception.Message)" -ForegroundColor Red
    }
} else {
    Write-Host "  ⚠ No sample video file found. Skipping upload test." -ForegroundColor Yellow
    Write-Host "  To test uploads, place a sample.mp4 file in one of these locations:" -ForegroundColor Yellow
    foreach ($path in $samplePaths) {
        Write-Host "    - $path" -ForegroundColor Yellow
    }
}

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "Testing Complete!" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "Summary:" -ForegroundColor White
Write-Host "  Test User: $testUser" -ForegroundColor Gray
Write-Host "  JWT Token: Available for manual testing" -ForegroundColor Gray
Write-Host ""
Write-Host "You can now use the JWT token for additional manual testing:" -ForegroundColor White
Write-Host "  `$token = '$token'" -ForegroundColor Gray


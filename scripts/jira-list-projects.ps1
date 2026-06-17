param(
    [string]$JiraEmail   = "18oct1990@gmail.com",
    [string]$JiraBaseUrl = "https://18oct1990.atlassian.net"
)

$secureToken = Read-Host "Enter your Jira API Token" -AsSecureString
$token = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureToken)
)

$b64     = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes("${JiraEmail}:${token}"))
$headers = @{ Authorization = "Basic $b64"; Accept = "application/json" }
$base    = $JiraBaseUrl.TrimEnd('/')

Write-Host "`nConnecting to Jira..." -ForegroundColor Cyan
try {
    $me = Invoke-RestMethod -Uri "$base/rest/api/3/myself" -Headers $headers -Method Get
    Write-Host "Logged in as: $($me.displayName)`n" -ForegroundColor Green
} catch {
    Write-Host "Connection failed: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "Your Jira Projects:" -ForegroundColor Cyan
Write-Host "-------------------"
try {
    $projects = Invoke-RestMethod -Uri "$base/rest/api/3/project/search" -Headers $headers -Method Get
    if ($projects.values.Count -eq 0) {
        Write-Host "No projects found. You need to create a project first." -ForegroundColor Yellow
    } else {
        $projects.values | ForEach-Object {
            Write-Host "  Key: $($_.key.PadRight(15)) Name: $($_.name)" -ForegroundColor Green
        }
    }
} catch {
    Write-Host "Failed: $($_.Exception.Message)" -ForegroundColor Red
}
Write-Host "`nUse the KEY value in the main jira-setup.ps1 script."

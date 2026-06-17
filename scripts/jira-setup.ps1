param(
    [string]$JiraEmail   = "18oct1990@gmail.com",
    [string]$JiraBaseUrl = "https://18oct1990.atlassian.net",
    [string]$JiraProject = "SCRUM"
)

$secureToken = Read-Host "Enter your Jira API Token" -AsSecureString
$token = [Runtime.InteropServices.Marshal]::PtrToStringAuto(
    [Runtime.InteropServices.Marshal]::SecureStringToBSTR($secureToken)
)

$creds   = "${JiraEmail}:${token}"
$b64     = [Convert]::ToBase64String([Text.Encoding]::ASCII.GetBytes($creds))
$headers = @{
    Authorization  = "Basic $b64"
    "Content-Type" = "application/json"
    Accept         = "application/json"
}
$base = $JiraBaseUrl.TrimEnd('/')

Write-Host "`n[1/4] Testing connection to Jira..." -ForegroundColor Cyan
try {
    $me = Invoke-RestMethod -Uri "$base/rest/api/3/myself" -Headers $headers -Method Get
    Write-Host "     Connected as: $($me.displayName) ($($me.emailAddress))" -ForegroundColor Green
} catch {
    Write-Host "     FAILED: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "`n[2/4] Fetching project and issue types..." -ForegroundColor Cyan
try {
    $project = Invoke-RestMethod -Uri "$base/rest/api/3/project/$JiraProject" -Headers $headers -Method Get
    Write-Host "     Project  : $($project.name) [$($project.key)]" -ForegroundColor Green
} catch {
    Write-Host "     FAILED to find project '$JiraProject': $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}
try {
    $issueTypes = Invoke-RestMethod -Uri "$base/rest/api/3/issuetype/project?projectId=$($project.id)" -Headers $headers -Method Get
    $storyType  = $issueTypes | Where-Object { $_.name -eq "Story" } | Select-Object -First 1
    if (-not $storyType) { $storyType = $issueTypes | Where-Object { $_.name -eq "Task" } | Select-Object -First 1 }
    if (-not $storyType) { $storyType = $issueTypes | Select-Object -First 1 }
    Write-Host "     IssueType: $($storyType.name)" -ForegroundColor Green
} catch {
    Write-Host "     FAILED to get issue types: $($_.Exception.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "`n[3/4] Creating User Story in Jira..." -ForegroundColor Cyan
$summary     = "Automated Documentation Sync - Javadoc to README"
$description = "As a developer, I want the project README.md to be automatically updated whenever I commit Java code changes, so that documentation is always in sync with the codebase without any manual effort. Acceptance Criteria: Trigger via Git post-commit hook, scan public classes and methods, extract Javadoc comments, update README.md, log warnings for missing Javadoc, no secrets in output, JUnit tests cover happy path and edge cases."

$body = @{
    fields = @{
        project     = @{ key = $JiraProject }
        summary     = $summary
        description = @{
            type    = "doc"
            version = 1
            content = @(
                @{
                    type    = "paragraph"
                    content = @(
                        @{ type = "text"; text = $description }
                    )
                }
            )
        }
        issuetype = @{ name = $storyType.name }
    }
} | ConvertTo-Json -Depth 10

try {
    $issue     = Invoke-RestMethod -Uri "$base/rest/api/3/issue" -Headers $headers -Method Post -Body $body
    $ticketId  = $issue.key
    $ticketUrl = "$base/browse/$ticketId"
    Write-Host "     Created : $ticketId" -ForegroundColor Green
    Write-Host "     URL     : $ticketUrl" -ForegroundColor Green
} catch {
    Write-Host "     FAILED: $($_.Exception.Message)" -ForegroundColor Red
    Write-Host "     Response: $($_.ErrorDetails.Message)" -ForegroundColor Red
    exit 1
}

Write-Host "`n[4/4] Transitioning story to In Progress..." -ForegroundColor Cyan
try {
    $transitions = Invoke-RestMethod -Uri "$base/rest/api/3/issue/$ticketId/transitions" -Headers $headers -Method Get
    $inProgress  = $transitions.transitions | Where-Object { $_.name -match "In Progress|Start" } | Select-Object -First 1
    if ($inProgress) {
        $transBody = @{ transition = @{ id = $inProgress.id } } | ConvertTo-Json
        Invoke-RestMethod -Uri "$base/rest/api/3/issue/$ticketId/transitions" -Headers $headers -Method Post -Body $transBody | Out-Null
        Write-Host "     Status: In Progress" -ForegroundColor Green
    } else {
        Write-Host "     No In Progress transition found - skipped" -ForegroundColor Yellow
    }
} catch {
    Write-Host "     Warning: Could not transition - $($_.Exception.Message)" -ForegroundColor Yellow
}

Write-Host "`n============================================" -ForegroundColor Cyan
Write-Host " JIRA SETUP COMPLETE" -ForegroundColor Green
Write-Host "============================================" -ForegroundColor Cyan
Write-Host " Ticket ID : $ticketId"
Write-Host " URL       : $ticketUrl"
Write-Host " Status    : In Progress"
Write-Host "============================================`n" -ForegroundColor Cyan
Write-Host "Copy the Ticket ID above and share it in chat to proceed with Step 1."

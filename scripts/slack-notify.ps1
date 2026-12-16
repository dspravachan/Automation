
param(
    [Parameter(Mandatory = $true)]
    [ValidateSet("SUCCESS", "FAILURE", "ABORTED", "UNSTABLE")]
    [string]$Status
)

$ErrorActionPreference = "Stop"

$webhookUrl = $env:SLACK_WEBHOOK_URL

if ([string]::IsNullOrWhiteSpace($webhookUrl)) {
    throw "Slack webhook credential is missing."
}

$jobName = $env:JOB_NAME
$buildNumber = $env:BUILD_NUMBER
$buildUrl = $env:BUILD_URL

$message = @"
*SMART PLACEMENT CI - $Status*

*Project:* Smart Placement Management System
*Job:* $jobName
*Build:* #$buildNumber
*Build URL:* $buildUrl
"@

$payload = @{
    text = $message
} | ConvertTo-Json -Compress

[Net.ServicePointManager]::SecurityProtocol = [Net.SecurityProtocolType]::Tls12

try {
    $response = Invoke-RestMethod `
        -Uri $webhookUrl `
        -Method Post `
        -ContentType "application/json; charset=utf-8" `
        -Body ([System.Text.Encoding]::UTF8.GetBytes($payload)) `
        -TimeoutSec 15

    if ($response -ne "ok") {
        throw "Unexpected response from Slack."
    }

    Write-Host "Slack notification sent successfully."
}
catch {
    Write-Error "Slack notification failed. Check the Jenkins credential and webhook configuration."
    exit 1
}

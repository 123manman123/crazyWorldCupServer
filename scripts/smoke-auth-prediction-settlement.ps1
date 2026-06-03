param(
    [string]$BaseUrl = "http://127.0.0.1:6545/api",
    [string]$AdminUsername = "admin",
    [string]$AdminPassword = "123456",
    [string]$UserPassword = "123456"
)

$ErrorActionPreference = "Stop"

function Write-Step {
    param([string]$Message)
    Write-Host ""
    Write-Host "==> $Message" -ForegroundColor Cyan
}

function Get-JsonBody {
    param([object]$Body)
    if ($null -eq $Body) {
        return $null
    }
    return ($Body | ConvertTo-Json -Depth 10 -Compress)
}

function Invoke-CwcApi {
    param(
        [Parameter(Mandatory = $true)][string]$Method,
        [Parameter(Mandatory = $true)][string]$Path,
        [object]$Body,
        [string]$AccessToken
    )

    $headers = @{}
    if ($AccessToken) {
        $headers["Authorization"] = "Bearer $AccessToken"
    }

    $invokeParams = @{
        Method      = $Method
        Uri         = "$BaseUrl$Path"
        Headers     = $headers
        ContentType = "application/json; charset=utf-8"
    }

    $jsonBody = Get-JsonBody -Body $Body
    if ($null -ne $jsonBody) {
        $invokeParams["Body"] = $jsonBody
    }

    $response = Invoke-RestMethod @invokeParams
    if ($null -eq $response) {
        throw "Empty response for $Method $Path"
    }
    if ($response.code -ne 0) {
        throw "API failed for $Method ${Path}: [$($response.code)] $($response.message)"
    }
    return $response.data
}

function Assert-True {
    param(
        [Parameter(Mandatory = $true)][bool]$Condition,
        [Parameter(Mandatory = $true)][string]$Message
    )
    if (-not $Condition) {
        throw $Message
    }
}

function Get-IntValue {
    param([object]$Value)
    if ($null -eq $Value) {
        return 0
    }
    return [int]$Value
}

$suffix = [DateTimeOffset]::Now.ToUnixTimeMilliseconds()
$nickname = "smoke_user_$suffix"
$phone = "139" + ($suffix.ToString().Substring(($suffix.ToString().Length - 8), 8))
$email = "smoke_$suffix@example.com"
$matchNo = "SMOKE-$suffix"
$kickoffFuture = [DateTimeOffset]::Now.AddHours(1).ToUnixTimeMilliseconds()
$kickoffFinished = [DateTimeOffset]::Now.AddMinutes(-5).ToUnixTimeMilliseconds()

$summary = [ordered]@{
    userNickname     = $nickname
    userId           = $null
    adminUserId      = $null
    matchId          = $null
    predictionId     = $null
    initialPoints    = 0
    rewardedPoints   = 0
    rankingAvailable = 0
}

try {
    Write-Step "Register smoke user"
    $registerResult = Invoke-CwcApi -Method "POST" -Path "/auth/register" -Body @{
        nickname = $nickname
        password = $UserPassword
        phone    = $phone
        email    = $email
    }
    $userToken = $registerResult.accessToken
    $summary.userId = $registerResult.userId
    Assert-True ($summary.userId -gt 0) "Register did not return userId."
    Assert-True (-not [string]::IsNullOrWhiteSpace($userToken)) "Register did not return access token."

    Write-Step "Verify current user session"
    $currentUser = Invoke-CwcApi -Method "GET" -Path "/auth/me" -AccessToken $userToken
    Assert-True ($currentUser.userId -eq $summary.userId) "Current user does not match registered user."

    Write-Step "Capture initial user points"
    $initialProfile = Invoke-CwcApi -Method "GET" -Path "/users/me/profile" -AccessToken $userToken
    $summary.initialPoints = Get-IntValue $initialProfile.availablePoints

    Write-Step "Admin login"
    $adminLoginResult = Invoke-CwcApi -Method "POST" -Path "/auth/admin-login" -Body @{
        username = $AdminUsername
        password = $AdminPassword
    }
    $adminToken = $adminLoginResult.accessToken
    $summary.adminUserId = $adminLoginResult.userId
    Assert-True ($summary.adminUserId -gt 0) "Admin login did not return admin userId."
    Assert-True (-not [string]::IsNullOrWhiteSpace($adminToken)) "Admin login did not return access token."

    Write-Step "Create temporary smoke match"
    $matchPayload = @{
        matchNo      = $matchNo
        stage        = "Group Stage"
        groupName    = "Group Z"
        homeTeamName = "Smoke Home $suffix"
        awayTeamName = "Smoke Away $suffix"
        homeScore    = $null
        awayScore    = $null
        status       = 0
        kickoffTime  = $kickoffFuture
        stadium      = "Smoke Stadium"
        city         = "Smoke City"
    }
    $summary.matchId = Invoke-CwcApi -Method "POST" -Path "/admin/matches" -Body $matchPayload -AccessToken $adminToken
    Assert-True ($summary.matchId -gt 0) "Create match did not return matchId."

    Write-Step "Submit prediction as smoke user"
    $predictionPayload = @{
        matchId           = $summary.matchId
        predictType       = 1
        predictHomeScore  = 2
        predictAwayScore  = 1
        predictOutcome    = $null
    }
    $summary.predictionId = Invoke-CwcApi -Method "POST" -Path "/predictions" -Body $predictionPayload -AccessToken $userToken
    Assert-True ($summary.predictionId -gt 0) "Create prediction did not return predictionId."

    Write-Step "Verify pending prediction record"
    $predictionPageBeforeSettle = Invoke-CwcApi -Method "GET" -Path "/predictions?current=1&size=20" -AccessToken $userToken
    $createdPrediction = @($predictionPageBeforeSettle.records | Where-Object { $_.id -eq $summary.predictionId }) | Select-Object -First 1
    Assert-True ($null -ne $createdPrediction) "Created prediction was not found in prediction list."
    Assert-True ($createdPrediction.settleStatus -eq 0) "Prediction should be pending before settlement."

    Write-Step "Finish the temporary match"
    $finishedMatchPayload = @{
        matchNo      = $matchNo
        stage        = "Group Stage"
        groupName    = "Group Z"
        homeTeamName = "Smoke Home $suffix"
        awayTeamName = "Smoke Away $suffix"
        homeScore    = 2
        awayScore    = 1
        status       = 2
        kickoffTime  = $kickoffFinished
        stadium      = "Smoke Stadium"
        city         = "Smoke City"
    }
    Invoke-CwcApi -Method "PUT" -Path "/admin/matches/$($summary.matchId)" -Body $finishedMatchPayload -AccessToken $adminToken | Out-Null

    Write-Step "Check settlement overview"
    $settlementMatches = Invoke-CwcApi -Method "GET" -Path "/admin/predictions/settlements/matches" -AccessToken $adminToken
    $settlementMatch = @($settlementMatches | Where-Object { $_.matchId -eq $summary.matchId }) | Select-Object -First 1
    Assert-True ($null -ne $settlementMatch) "Temporary match was not found in settlement overview."
    Assert-True ([bool]$settlementMatch.canSettle) "Temporary match should be eligible for settlement."

    Write-Step "Settle the prediction"
    $settleResult = Invoke-CwcApi -Method "POST" -Path "/admin/predictions/settlements/$($summary.matchId)" -Body @{
        operatorUserId = $summary.adminUserId
        forceResettle  = $false
    } -AccessToken $adminToken
    $summary.rewardedPoints = Get-IntValue $settleResult.totalRewardPoints
    Assert-True ($summary.rewardedPoints -eq 5) "Expected exact-score reward to be 5 points, got $($summary.rewardedPoints)."

    Write-Step "Verify settled prediction"
    $predictionPageAfterSettle = Invoke-CwcApi -Method "GET" -Path "/predictions?current=1&size=20" -AccessToken $userToken
    $settledPrediction = @($predictionPageAfterSettle.records | Where-Object { $_.id -eq $summary.predictionId }) | Select-Object -First 1
    Assert-True ($null -ne $settledPrediction) "Settled prediction was not found in prediction list."
    Assert-True ($settledPrediction.settleStatus -eq 1) "Prediction should be settled after settlement."
    Assert-True ((Get-IntValue $settledPrediction.rewardPoints) -eq 5) "Settled prediction rewardPoints should be 5."

    Write-Step "Verify user profile points"
    $finalProfile = Invoke-CwcApi -Method "GET" -Path "/users/me/profile" -AccessToken $userToken
    $finalAvailablePoints = Get-IntValue $finalProfile.availablePoints
    Assert-True (($finalAvailablePoints - $summary.initialPoints) -eq 5) "User available points delta should be 5."

    Write-Step "Verify point log"
    $pointLogs = Invoke-CwcApi -Method "GET" -Path "/users/me/point-logs" -AccessToken $userToken
    $predictionPointLog = @($pointLogs | Where-Object {
        $_.sourceType -eq "PREDICTION" -and $_.sourceId -eq $summary.predictionId
    }) | Select-Object -First 1
    Assert-True ($null -ne $predictionPointLog) "Prediction point log was not found."
    Assert-True ((Get-IntValue $predictionPointLog.changePoints) -eq 5) "Prediction point log should record +5 points."

    Write-Step "Verify ranking entry"
    $rankingPage = Invoke-CwcApi -Method "GET" -Path "/rankings?current=1&size=100"
    $rankingItem = @($rankingPage.records | Where-Object { $_.userId -eq $summary.userId }) | Select-Object -First 1
    Assert-True ($null -ne $rankingItem) "Smoke user was not found in ranking list."
    $summary.rankingAvailable = Get-IntValue $rankingItem.availablePoints
    Assert-True ($summary.rankingAvailable -eq $finalAvailablePoints) "Ranking available points do not match profile."

    Write-Step "Smoke chain passed"
    $summary | ConvertTo-Json -Depth 5
}
catch {
    Write-Error $_
    exit 1
}

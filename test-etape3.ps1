$api = "http://localhost:8080/credit-service/api"
function Token($user) {
    (Invoke-RestMethod -Method Post -Uri "http://localhost:8180/realms/ebank/protocol/openid-connect/token" `
        -Body @{grant_type='password';client_id='ebank-angular';username=$user;password='1234'}).access_token
}
function Call($label, $user, $method, $path, $body) {
    $p = @{ Uri = "$api$path"; Method = $method; UseBasicParsing = $true
            Headers = @{ Authorization = "Bearer $(Token $user)" } }
    if ($body) { $p.Body = ($body | ConvertTo-Json); $p.ContentType = 'application/json' }
    try { $r = Invoke-WebRequest @p; $code = [int]$r.StatusCode; $text = $r.Content }
    catch { $code = [int]$_.Exception.Response.StatusCode; $text = "" }
    Write-Host "`n$label -> $code"
    if ($text) { Write-Host $text }
    if ($text) { $text | ConvertFrom-Json }
}

$c = Call "1. client1 depose (201)" client1 Post "/credits" @{amount=50000;durationMonths=36}
$ref = $c.reference
if (-not $ref) { Write-Host "Depot impossible, arret."; return }
$null = Call "2. client2 lit la demande de client1 (403)" client2 Get "/credits/$ref"
$null = Call "3. client1 ouvre le tableau de bord (403)" client1 Get "/dashboard"
$null = Call "4. client1 tente de decider (403)" client1 Post "/credits/$ref/decision" @{accepted=$true;reason="test"}
$null = Call "5. conseiller accepte (200)" conseiller Post "/credits/$ref/decision" @{accepted=$true;reason="Dossier complet"}
$null = Call "6. seconde decision (409)" conseiller Post "/credits/$ref/decision" @{accepted=$false;reason="test"}
$null = Call "7. tableau de bord (200)" conseiller Get "/dashboard"

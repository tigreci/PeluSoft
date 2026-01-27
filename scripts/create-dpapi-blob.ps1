param(
    [string]$SecretName = "db-passphrase",
    [string]$OutputDir = "$env:APPDATA\PeluSoft\secrets"
)

if (-Not (Test-Path $OutputDir)) { New-Item -ItemType Directory -Path $OutputDir -Force | Out-Null }

Write-Host "Ingrese la passphrase (se ocultará):"
$secure = Read-Host -AsSecureString

# Convert SecureString to BSTR and then to plain Unicode bytes
$bstr = [System.Runtime.InteropServices.Marshal]::SecureStringToBSTR($secure)
$plain = [System.Runtime.InteropServices.Marshal]::PtrToStringBSTR($bstr)
[System.Runtime.InteropServices.Marshal]::ZeroFreeBSTR($bstr)
$bytes = [System.Text.Encoding]::Unicode.GetBytes($plain)

# Protect bytes using DPAPI (CurrentUser scope)
$protected = [System.Security.Cryptography.ProtectedData]::Protect($bytes, $null, [System.Security.Cryptography.DataProtectionScope]::CurrentUser)
$b64 = [System.Convert]::ToBase64String($protected)

$outFile = Join-Path $OutputDir ($SecretName + ".blob")
Set-Content -Path $outFile -Value $b64 -Encoding ASCII -Force
Write-Host "Secret written to: $outFile"

# Clear variables
$plain = $null
$bytes = $null
$protected = $null
$b64 = $null

Write-Host "Done."

<#
.SYNOPSIS
  Signs the built "playStore" release APK (no in-app updater) for other app stores.

.DESCRIPTION
  Build first (android\gradlew.bat assemblePlayStoreRelease). apksigner asks for the keystore
  password itself. Never touches pennymere-update.json or README.md: the store file is not the one
  that installed apps update to.

  Output: releases\dist\v<version>-store\PennyMere-v<version>-store.apk (ignored by git).
#>
param(
    [string]$Keystore = 'D:\dev\keystores\ledgerflow-release.jks',
    [string]$BuildTools = 'D:\dev\android-sdk\build-tools\36.0.0'
)

$ErrorActionPreference = 'Stop'
$root = Split-Path $PSScriptRoot -Parent
$unsigned = Join-Path $root 'android\app\build\outputs\apk\playStore\release\app-playStore-release-unsigned.apk'
if (-not (Test-Path $unsigned)) { throw "Store APK not found. Build it first: $unsigned" }
if (-not (Test-Path $Keystore)) { throw "Keystore not found: $Keystore" }
if (-not $env:JAVA_HOME) { $env:JAVA_HOME = 'D:\dev\jdk' }

$gradle = [System.IO.File]::ReadAllText((Join-Path $root 'android\app\build.gradle.kts'))
$pin = [regex]::Match($gradle, '"EXPECTED_SIGNING_CERT_SHA256",\s*"([0-9a-f]{64})"')
if (-not $pin.Success) { throw 'Could not read the certificate pin from build.gradle.kts.' }
$expected = $pin.Groups[1].Value

$aapt2 = Join-Path $BuildTools 'aapt2.exe'
$zipalign = Join-Path $BuildTools 'zipalign.exe'
$apksigner = Join-Path $BuildTools 'apksigner.bat'

$dump = & $aapt2 dump badging $unsigned
$badging = ($dump | Select-String '^package:').Line
if ($badging -notmatch "name='com\.pennymere\.app' versionCode='(\d+)' versionName='([^']+)'") { throw 'Unexpected package or version.' }
$versionName = $Matches[2]
if ($dump | Select-String 'application-debuggable') { throw 'The APK is debuggable.' }
if ($dump | Select-String 'REQUEST_INSTALL_PACKAGES') { throw 'This is the direct build: the store APK must not ask to install apps.' }

$distDir = Join-Path $PSScriptRoot "dist\v$versionName-store"
$null = New-Item -ItemType Directory -Force $distDir
$signed = Join-Path $distDir "PennyMere-v$versionName-store.apk"
if (Test-Path $signed) { throw "$signed already exists. Move or delete it before signing again." }
$aligned = Join-Path $distDir 'aligned.tmp.apk'

try {
    & $zipalign -f -P 16 4 $unsigned $aligned
    if ($LASTEXITCODE -ne 0) { throw 'zipalign failed.' }
    Write-Host ''
    Write-Host 'Type the PennyMere keystore password (nothing shows while you type), then press Enter:'
    & $apksigner sign --ks $Keystore --v1-signing-enabled false --v2-signing-enabled true `
        --v3-signing-enabled true --v4-signing-enabled false --out $signed $aligned
    if ($LASTEXITCODE -ne 0) {
        Remove-Item $signed -ErrorAction SilentlyContinue
        throw 'Signing failed. Wrong password? Run this again.'
    }
}
finally { Remove-Item $aligned -ErrorAction SilentlyContinue }

$certs = & $apksigner verify --print-certs $signed
if ($LASTEXITCODE -ne 0) { Remove-Item $signed; throw 'The signed APK did not verify.' }
if (-not ($certs | Select-String "certificate SHA-256 digest:\s*$expected")) { Remove-Item $signed; throw 'Signed with the wrong key.' }

Write-Host ''
Write-Host "Signed : $signed"
Write-Host "SHA-256: $((Get-FileHash $signed -Algorithm SHA256).Hash.ToLowerInvariant())"

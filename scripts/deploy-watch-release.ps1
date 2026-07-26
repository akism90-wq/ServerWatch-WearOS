$ErrorActionPreference = "Stop"

$projectRoot = Split-Path -Parent $PSScriptRoot
$gradleWrapper = Join-Path $projectRoot "gradlew.bat"
$apkPath = Join-Path $projectRoot "app\build\outputs\apk\release\app-release.apk"
$adb = Join-Path $env:LOCALAPPDATA "Android\Sdk\platform-tools\adb.exe"
$javaHome = "C:\Program Files\Android\Android Studio\jbr"
$packageName = "com.akism90.serverwatch"

if (-not (Test-Path $javaHome)) {
    throw "Android Studio JDK not found at: $javaHome"
}

if (-not (Test-Path $adb)) {
    throw "ADB not found at: $adb"
}

$env:JAVA_HOME = $javaHome
$env:Path = "$javaHome\bin;$env:Path"

Write-Host "Building signed ServerWatch release APK..."
& $gradleWrapper assembleRelease

if ($LASTEXITCODE -ne 0) {
    throw "Gradle release build failed."
}

if (-not (Test-Path $apkPath)) {
    throw "Release APK not found at: $apkPath"
}

$devices = @(
& $adb devices |
        Select-Object -Skip 1 |
        ForEach-Object {
            if ($_ -match "^(?<serial>.+?)\s+device$") {
                $Matches["serial"]
            }
        } |
        Select-Object -Unique
)

if ($devices.Count -eq 0) {
    throw "No ADB device is connected."
}

if ($devices.Count -gt 1) {
    # Prefer the normal mDNS entry over Samsung's duplicate "(2)" entry.
    $preferredDevice = $devices |
        Where-Object { $_ -notmatch "\(\d+\)" } |
        Select-Object -First 1

    if ($null -eq $preferredDevice) {
        Write-Host "Multiple ADB devices found:"
        $devices | ForEach-Object { Write-Host "  $_" }

        throw "Unable to determine the target watch automatically."
    }

    $device = $preferredDevice
}
else {
    $device = $devices[0]
}

Write-Host "Target watch: $device"
Write-Host "Removing any existing debug/release installation..."

& $adb -s $device uninstall $packageName | Out-Host

Write-Host "Installing signed release APK..."

& $adb -s $device install $apkPath

if ($LASTEXITCODE -ne 0) {
    throw "APK installation failed."
}

Write-Host
Write-Host "ServerWatch release deployed successfully."
Write-Host "Backend: https://grey-area.tail27a9c3.ts.net/serverwatch/status+

"
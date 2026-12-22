#Requires -Version 7
param(
	[string]$Device = $env:ANDROID_SERIAL,
	[switch]$SkipBuild
)
$ErrorActionPreference = 'Stop'
$root = $PSScriptRoot
if (-not (Test-Path "$root\local.properties")) {
	$sdk = $env:ANDROID_HOME ?? $env:ANDROID_SDK_ROOT ?? $env:ANDROID_SDK
	if (-not $sdk) { throw 'Set ANDROID_HOME to your Android SDK path.' }
	"sdk.dir=$(($sdk -replace '\\', '/') -replace ':', '\:')" | Set-Content "$root\local.properties"
}
if (-not $SkipBuild) {
	& "$root\gradlew.bat" assemblePhoneFullDebug --console=plain
	if ($LASTEXITCODE) { exit $LASTEXITCODE }
}
$adbArgs = if ($Device) { @('-s', $Device) } else { @() }
# The build makes an APK for each ABI and a universal one: install the one for the device's ABI.
$apkDir = "$root\build\outputs\apk\phoneFull\debug"
$abis = (adb @adbArgs shell getprop ro.product.cpu.abilist) -split ',' | ForEach-Object { $_.Trim() } | Where-Object { $_ }
$apk = $null
foreach ($abi in $abis) {
	$apk = Get-ChildItem "$apkDir\*-$abi-*.apk" -ErrorAction SilentlyContinue | Select-Object -First 1
	if ($apk) { break }
}
if (-not $apk) { $apk = Get-ChildItem "$apkDir\*-universal-*.apk" -ErrorAction SilentlyContinue | Select-Object -First 1 }
if (-not $apk) { throw 'No APK found.' }
Write-Host "Installing $($apk.Name)"
adb @adbArgs install -r -d $apk.FullName
if ($LASTEXITCODE) { exit $LASTEXITCODE }

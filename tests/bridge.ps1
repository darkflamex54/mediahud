# Runs on Windows PowerShell 5.1: checks the helper starts and its artwork code works.
$ErrorActionPreference = 'Stop'
$script = Join-Path $PSScriptRoot '..\src\main\resources\mediahud-bridge.ps1'

# 1. Run it as the mod does: send a command, then close its input so it exits.
$psi = New-Object System.Diagnostics.ProcessStartInfo 'powershell.exe', "-NoProfile -NonInteractive -ExecutionPolicy Bypass -File `"$script`""
$psi.UseShellExecute = $false
$psi.RedirectStandardInput = $true
$psi.RedirectStandardOutput = $true
$p = [System.Diagnostics.Process]::Start($psi)
$p.StandardInput.WriteLine('pref AppleMusic')
Start-Sleep -Seconds 6
$p.StandardInput.Close()
$exited = $p.WaitForExit(10000)
if (-not $exited) { $p.Kill() }
$lines = @($p.StandardOutput.ReadToEnd() -split "`r?`n" | Where-Object { $_ })
Write-Host "exited on its own: $exited"
$lines | Select-Object -First 5 | ForEach-Object { Write-Host "output: $_" }
if (-not $exited) { throw 'helper did not exit when the game closed its input' }
if ($lines.Count -eq 0) { throw 'no output' }
if ($lines[0].StartsWith("E`t")) {
    throw [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($lines[0].Substring(2)))
}

# 2. Load the helper's setup and functions (everything before its main loop) and read real artwork.
$source = Get-Content $script -Raw
$setup = $source.Substring(0, $source.IndexOf("`$pref = ''"))
. ([scriptblock]::Create($setup))

$png = Join-Path $env:TEMP 'art.png'
$bmp = New-Object System.Drawing.Bitmap 100, 100
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.Clear([System.Drawing.Color]::FromArgb(255, 250, 45, 72))
$g.Dispose(); $bmp.Save($png); $bmp.Dispose()

$null = [Windows.Storage.StorageFile, Windows.Storage, ContentType = WindowsRuntime]
$file = Await ([Windows.Storage.StorageFile]::GetFileFromPathAsync($png)) ([Windows.Storage.StorageFile])
$reference = [Windows.Storage.Streams.RandomAccessStreamReference, Windows.Storage.Streams, ContentType = WindowsRuntime]::CreateFromFile($file)
$bytes = [Convert]::FromBase64String((Get-Art $reference))
Write-Host "art bytes: $($bytes.Length), first pixel: $($bytes[0]),$($bytes[1]),$($bytes[2])"
if ($bytes.Length -ne 3072 -or [Math]::Abs($bytes[0] - 250) -gt 3) { throw 'artwork is wrong' }

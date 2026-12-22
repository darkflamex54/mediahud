# Reads the Windows "now playing" session and prints it for the Media HUD mod.
# Output: tab-separated lines. Input: toggle | next | prev | pref <name>.
$ErrorActionPreference = 'Stop'
$utf8 = New-Object System.Text.UTF8Encoding $false
$out = New-Object System.IO.StreamWriter([Console]::OpenStandardOutput(), $utf8)
$out.AutoFlush = $true
$stdin = New-Object System.IO.StreamReader([Console]::OpenStandardInput(), $utf8)

function B64([string]$s) { if ($s) { [Convert]::ToBase64String($utf8.GetBytes($s)) } else { '' } }

try {
    Add-Type -AssemblyName System.Runtime.WindowsRuntime
    Add-Type -AssemblyName System.Drawing
    $null = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager, Windows.Media.Control, ContentType = WindowsRuntime]
    $null = [Windows.Storage.Streams.IRandomAccessStreamWithContentType, Windows.Storage.Streams, ContentType = WindowsRuntime]

    $asTask = ([System.WindowsRuntimeSystemExtensions].GetMethods() | Where-Object {
        $_.Name -eq 'AsTask' -and $_.GetParameters().Count -eq 1 -and
        $_.GetParameters()[0].ParameterType.Name -eq 'IAsyncOperation`1' })[0]
    $asStream = ([System.IO.WindowsRuntimeStreamExtensions].GetMethods() | Where-Object {
        $_.Name -eq 'AsStreamForRead' -and $_.GetParameters().Count -eq 1 })[0]

    function Await($op, $type) {
        $task = $asTask.MakeGenericMethod($type).Invoke($null, @($op))
        if (-not $task.Wait(3000)) { throw 'Windows media call timed out' }
        $task.Result
    }

    $managerType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionManager]
    $propsType = [Windows.Media.Control.GlobalSystemMediaTransportControlsSessionMediaProperties]
    $manager = Await ($managerType::RequestAsync()) $managerType
} catch {
    $out.WriteLine("E`t" + (B64 $_.Exception.Message))
    exit 1
}

function Get-Art($thumbnail) {
    $stream = Await ($thumbnail.OpenReadAsync()) ([Windows.Storage.Streams.IRandomAccessStreamWithContentType])
    $net = $asStream.Invoke($null, @($stream))
    $source = [System.Drawing.Image]::FromStream($net)
    $small = New-Object System.Drawing.Bitmap 32, 32
    $g = [System.Drawing.Graphics]::FromImage($small)
    $g.InterpolationMode = [System.Drawing.Drawing2D.InterpolationMode]::HighQualityBicubic
    $side = [Math]::Min($source.Width, $source.Height)
    $from = New-Object System.Drawing.Rectangle ([int](($source.Width - $side) / 2)), ([int](($source.Height - $side) / 2)), $side, $side
    $to = New-Object System.Drawing.Rectangle 0, 0, 32, 32
    $g.DrawImage($source, $to, $from, [System.Drawing.GraphicsUnit]::Pixel)
    $bytes = New-Object byte[] 3072
    $i = 0
    for ($y = 0; $y -lt 32; $y++) {
        for ($x = 0; $x -lt 32; $x++) {
            $c = $small.GetPixel($x, $y)
            $bytes[$i++] = $c.R; $bytes[$i++] = $c.G; $bytes[$i++] = $c.B
        }
    }
    $g.Dispose(); $small.Dispose(); $source.Dispose(); $net.Dispose()
    [Convert]::ToBase64String($bytes)
}

$pref = ''
$artKey = ''
$artTries = 0
$session = $null
$pending = $stdin.ReadLineAsync()

while ($true) {
    while ($pending.IsCompleted) {
        $cmd = $pending.Result
        if ($null -eq $cmd) { exit 0 }   # the game closed
        try {
            if ($cmd.StartsWith('pref ')) { $pref = $cmd.Substring(5).Trim() }
            elseif ($session) {
                if ($cmd -eq 'toggle') { $null = Await ($session.TryTogglePlayPauseAsync()) ([bool]) }
                elseif ($cmd -eq 'next') { $null = Await ($session.TrySkipNextAsync()) ([bool]) }
                elseif ($cmd -eq 'prev') { $null = Await ($session.TrySkipPreviousAsync()) ([bool]) }
            }
        } catch { }
        $pending = $stdin.ReadLineAsync()
    }

    try {
        $session = $null
        $all = @($manager.GetSessions())
        if ($pref) { $session = $all | Where-Object { $_.SourceAppUserModelId -like "*$pref*" } | Select-Object -First 1 }
        if (-not $session) {
            $session = $manager.GetCurrentSession()
            if (-not $session -or $session.GetPlaybackInfo().PlaybackStatus -ne 'Playing') {
                $playing = $all | Where-Object { $_.GetPlaybackInfo().PlaybackStatus -eq 'Playing' } | Select-Object -First 1
                if ($playing) { $session = $playing }
            }
        }
        if (-not $session) { $out.WriteLine('N') }
        else {
            $props = Await ($session.TryGetMediaPropertiesAsync()) $propsType
            $time = $session.GetTimelineProperties()
            $status = $session.GetPlaybackInfo().PlaybackStatus.ToString()
            $age = [long]([DateTimeOffset]::Now - $time.LastUpdatedTime).TotalMilliseconds
            if ($age -lt 0 -or $age -gt 86400000) { $age = 0 }
            $app = $session.SourceAppUserModelId
            $out.WriteLine((@('S', $status, (B64 $app), (B64 $props.Title), (B64 $props.Artist), (B64 $props.AlbumTitle),
                [long]($time.Position - $time.StartTime).TotalMilliseconds,
                [long]($time.EndTime - $time.StartTime).TotalMilliseconds, $age) -join "`t"))

            # Artwork can arrive a moment after the title, so re-read it a few times per track.
            $key = "$app|$($props.Title)|$($props.Artist)"
            if ($key -ne $artKey) { $artKey = $key; $artTries = 0; $out.WriteLine('C') }
            if ($artTries -lt 7) {
                if (($artTries % 3) -eq 0 -and $props.Thumbnail) {
                    try { $out.WriteLine("A`t" + (Get-Art $props.Thumbnail)) } catch { }
                }
                $artTries++
            }
        }
    } catch {
        $out.WriteLine('N')
    }
    Start-Sleep -Milliseconds 400
}

# Guarda una captura de toda la pantalla en docs/capturas/<nombre>.png
param([Parameter(Mandatory=$true)][string]$nombre, [int]$espera = 2)
Start-Sleep -Seconds $espera
Add-Type @"
using System; using System.Runtime.InteropServices;
public class Dpi { [DllImport("user32.dll")] public static extern bool SetProcessDPIAware(); }
"@
[Dpi]::SetProcessDPIAware() | Out-Null
Add-Type -AssemblyName System.Windows.Forms, System.Drawing
$area = [System.Windows.Forms.SystemInformation]::VirtualScreen
$bmp = New-Object System.Drawing.Bitmap $area.Width, $area.Height
$g = [System.Drawing.Graphics]::FromImage($bmp)
$g.CopyFromScreen($area.X, $area.Y, 0, 0, $bmp.Size)
$dir = Join-Path $PSScriptRoot 'capturas'
New-Item -ItemType Directory -Force -Path $dir | Out-Null
$ruta = Join-Path $dir "$nombre.png"
$bmp.Save($ruta, [System.Drawing.Imaging.ImageFormat]::Png)
$g.Dispose(); $bmp.Dispose()
Write-Host "Captura guardada: $ruta"

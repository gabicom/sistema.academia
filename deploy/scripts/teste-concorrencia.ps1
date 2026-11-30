# Windows PowerShell 5.1+ :  .\teste-concorrencia.ps1 -Url http://IP_OU_DOMINIO
param([Parameter(Mandatory=$true)][string]$Url)
$alvo = "$Url/api/planos"
$jobs = 1..5 | ForEach-Object {
  Start-Job -ArgumentList $alvo, $_ -ScriptBlock {
    param($u, $i)
    $sw = [Diagnostics.Stopwatch]::StartNew()
    try { $c = (Invoke-WebRequest -Uri $u -UseBasicParsing -TimeoutSec 10).StatusCode }
    catch { $c = if ($_.Exception.Response) { [int]$_.Exception.Response.StatusCode } else { 'ERRO' } }
    "requisicao ${i}: HTTP $c em $($sw.ElapsedMilliseconds) ms"
  }
}
$jobs | Wait-Job | Receive-Job
$jobs | Remove-Job

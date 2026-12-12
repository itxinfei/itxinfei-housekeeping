param(
    [string]$BaseUrl = "http://127.0.0.1:11505/trade",
    [long]$EnterpriseId = 2088721026178279,
    [decimal]$Amount = 0.01,
    [int]$TimeoutSeconds = 600,
    [int]$IntervalSeconds = 10,
    [switch]$AutoRefund,
    [string]$MysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    [string]$DbHost = "192.168.20.88",
    [string]$DbUser = "itxinfei-housekeeping",
    [string]$DbPassword = "123456",
    [string]$DbName = "itxinfei-housekeeping_trade"
)

# 沙箱扫码支付观察脚本
# 下单 -> 落地二维码图片 -> 轮询交易状态（优先读库，回调改单后立刻可见）-> 可选自动退款
# 用法：pwsh scripts\sandbox-pay-watch.ps1
#       pwsh scripts\sandbox-pay-watch.ps1 -AutoRefund -TimeoutSeconds 900

$ErrorActionPreference = "Stop"

function Write-Step([string]$msg) {
    Write-Host ("[{0}] {1}" -f (Get-Date -Format "HH:mm:ss"), $msg)
}

function Get-LocalState([string]$orderNo) {
    $out = & $MysqlExe "--host=$DbHost" "--port=3306" "--user=$DbUser" "--password=$DbPassword" "-N" "-B" "-e" `
        "SELECT trading_state, IFNULL(transaction_id,'') FROM $DbName.trading WHERE trading_order_no=$orderNo" 2>$null
    if (-not $out) { return $null }
    $parts = ($out -join "`n").Trim() -split "`t"
    if ($parts.Length -lt 1) { return $null }
    return @{ state = [int]$parts[0]; txid = $(if ($parts.Length -gt 1) { $parts[1] } else { "" }) }
}

$orderNo = [DateTimeOffset]::Now.ToUnixTimeMilliseconds().ToString()
$body = @{
    enterpriseId   = $EnterpriseId
    productAppId   = "xinfei.orders"
    productOrderNo = [long]$orderNo
    tradingChannel = "ALI_PAY"
    tradingAmount  = $Amount
    memo           = "sandbox-watch"
    changeChannel  = $false
} | ConvertTo-Json -Compress

Write-Step "下单 enterpriseId=$EnterpriseId amount=$Amount"
try {
    $resp = Invoke-RestMethod -Uri "$BaseUrl/inner/native" -Method Post -ContentType "application/json;charset=utf-8" -Body $body -TimeoutSec 30
} catch {
    # /inner 接口的错误走 INNER_ERROR 响应头（Base64 code|message），取不到再看异常文本
    $detail = $_.Exception.Message
    try {
        $hv = $_.Exception.Response.Headers.GetValues("INNER_ERROR") | Select-Object -First 1
        if ($hv) { $detail = [Text.Encoding]::UTF8.GetString([Convert]::FromBase64String($hv)) }
    } catch {}
    Write-Step "下单失败：$detail"
    if ($detail -match "ACQ\.SYSTEM_ERROR|系统异常") {
        Write-Step "支付宝沙箱后端系统异常。官方维护窗口：每周日 12:00 至周一 12:00，窗口内下单/查单会间歇失败，稍后重试。"
    }
    exit 1
}
$tradingOrderNo = $resp.tradingOrderNo
Write-Step "交易号 $tradingOrderNo 渠道 $($resp.tradingChannel)"

$qrDir = Join-Path $env:TEMP "sandbox-qr"
New-Item -ItemType Directory -Force -Path $qrDir | Out-Null
$qrPath = Join-Path $qrDir "qr-$tradingOrderNo.png"
$b64 = $resp.qrCode -replace '^data:image/\w+;base64,', ''
[IO.File]::WriteAllBytes($qrPath, [Convert]::FromBase64String($b64))
Write-Step "二维码已保存：$qrPath"

$deadline = (Get-Date).AddSeconds($TimeoutSeconds)
$paid = $false
$txid = ""
$stateNames = @{ 1 = "未创建"; 2 = "待付款"; 3 = "付款中"; 4 = "已付款"; 5 = "已取消"; 6 = "已退款" }
$apiWarned = $false

while ((Get-Date) -lt $deadline) {
    Start-Sleep -Seconds $IntervalSeconds

    $local = Get-LocalState $tradingOrderNo
    if ($local) {
        $st = $local.state
        $txid = $local.txid
        $src = "库"
    } else {
        try {
            $q = Invoke-RestMethod -Uri "$BaseUrl/inner/tradings/findTradResultByTradingOrderNo?tradingOrderNo=$tradingOrderNo" -TimeoutSec 20
            $st = [int]$q.tradingState
            $txid = $q.transactionId
            $src = "查单接口"
        } catch {
            if (-not $apiWarned) {
                Write-Step "查单接口暂时不可用（沙箱系统异常），继续读库观察"
                $apiWarned = $true
            }
            continue
        }
    }

    $name = $stateNames[$st]
    if (-not $name) { $name = "状态$st" }
    Write-Step "[$src] tradingState=$st（$name） transactionId=$txid"
    if ($st -eq 4) { $paid = $true; break }
    if ($st -eq 5) { Write-Step "交易已取消，停止观察"; break }
}

if (-not $paid) {
    Write-Step "超时仍未付款。沙箱周日 12:00 至周一 12:00 维护期间会卡在待付款，属正常。"
    Write-Step "二维码：$qrPath"
    exit 2
}

Write-Step "付款成功，transactionId=$txid"

if ($AutoRefund) {
    Write-Step "发起退款 $Amount 元"
    try {
        $rf = Invoke-RestMethod -Uri "$BaseUrl/inner/refund-record/refund?tradingOrderNo=$tradingOrderNo&refundAmount=$Amount" -Method Post -TimeoutSec 30
        $rf | ConvertTo-Json -Depth 4 -Compress | Write-Host
        Start-Sleep -Seconds 5
        $rs = & $MysqlExe "--host=$DbHost" "--port=3306" "--user=$DbUser" "--password=$DbPassword" "-N" "-B" "-e" `
            "SELECT refund_status, IFNULL(refund_id,'') FROM $DbName.refund_record WHERE trading_order_no=$tradingOrderNo" 2>$null
        Write-Step "退款记录（refund_status, refund_id）：$rs"
    } catch {
        Write-Step "退款失败：$($_.Exception.Message)"
        exit 3
    }
}

Write-Step "完成。交易号 $tradingOrderNo"

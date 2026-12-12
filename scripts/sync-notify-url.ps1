param(
    [string]$Domain = "",
    [string]$CpolarLog = "D:\devops\cpolar\tunnel.log",
    [string]$MysqlExe = "C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe",
    [string]$DbHost = "192.168.20.88",
    [string]$DbUser = "itxinfei-housekeeping",
    [string]$DbPassword = "123456",
    [string]$DbName = "itxinfei-housekeeping_trade",
    [long]$AliEnterpriseId = 2088721026178279,
    [long]$WxEnterpriseId = 1561414331
)

# cpolar 免费版每次重启换域名：从隧道日志取当前公网域名，回写 pay_channel.notify_url 并验证回调可达
# 用法：pwsh scripts\sync-notify-url.ps1
#       pwsh scripts\sync-notify-url.ps1 -Domain https://xxxx.r3.cpolar.cn

$ErrorActionPreference = "Stop"

if (-not $Domain) {
    if (-not (Test-Path -LiteralPath $CpolarLog)) {
        throw "未指定 -Domain，且隧道日志不存在：$CpolarLog"
    }
    $logText = Get-Content -LiteralPath $CpolarLog -Raw
    $matches = [regex]::Matches($logText, 'https://[A-Za-z0-9\-\.]+\.cpolar\.(cn|top)')
    if ($matches.Count -eq 0) { throw "隧道日志里没有找到 cpolar 域名，请手动传 -Domain" }
    $Domain = $matches[$matches.Count - 1].Value
}
$Domain = $Domain.TrimEnd('/')
Write-Host "使用公网域名：$Domain"

$aliNotify = "$Domain/trade/open/notify/alipay/$AliEnterpriseId"
$wxNotify = "$Domain/trade/open/notify/wx/$WxEnterpriseId"

$sql = @"
UPDATE pay_channel SET notify_url='$aliNotify', update_time=NOW() WHERE enterprise_id=$AliEnterpriseId AND channel_label='ALI_PAY';
UPDATE pay_channel SET notify_url='$wxNotify', update_time=NOW() WHERE enterprise_id=$WxEnterpriseId AND channel_label='WECHAT_PAY';
SELECT channel_label, enterprise_id, enable_flag, notify_url FROM pay_channel
 WHERE enterprise_id IN ($AliEnterpriseId, $WxEnterpriseId) ORDER BY channel_label;
"@

& $MysqlExe "--host=$DbHost" "--port=3306" "--user=$DbUser" "--password=$DbPassword" "-D" $DbName "-e" $sql 2>$null
if ($LASTEXITCODE -ne 0) { throw "回写数据库失败，mysql exit=$LASTEXITCODE" }

foreach ($url in @($aliNotify, $wxNotify)) {
    $code = & curl.exe -s -o NUL -w "%{http_code}" --max-time 20 $url
    Write-Host ("{0}  ->  HTTP {1}" -f $url, $code)
    if ($code -ne "200") { Write-Host "回调地址不可达，检查 cpolar 隧道与 11505 服务" -ForegroundColor Yellow }
}

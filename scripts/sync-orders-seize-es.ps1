<#
.SYNOPSIS
    把 MySQL 抢单池表 orders_seize 同步进 Elasticsearch 索引 orders_seize。

.DESCRIPTION
    正常链路是 MySQL binlog -> canal -> RabbitMQ -> itxinfei-housekeeping-orders-seize 的 OrdersSeizeSyncHandler
    -> ES。canal 未部署时这条链路断开，师傅端「附近订单」列表恒为空。
    本脚本用于本地/测试环境补数：直接读库、写 ES，字段集合严格对齐 OrdersSeizeInfo，
    不写 lon/lat/sort_by/is_time_out/pay_success_time 之类的表字段
    （文档类未声明的字段会让客户端反序列化抛 Failed to decode response）。

    幂等：索引不存在则按固定 mapping 创建，存在则复用；文档按订单 id 覆盖写入。
    重放可修复"文档里混进多余字段"的历史脏数据。

.PARAMETER MySqlHost
    默认 192.168.20.88

.PARAMETER EsHost
    默认 192.168.20.88
    凭据固定为 itxinfei-housekeeping/123456（MySQL）与无认证 ES 9200，与 AGENTS.md 的中间件口径一致。

.EXAMPLE
    pwsh scripts/sync-orders-seize-es.ps1
    pwsh scripts/sync-orders-seize-es.ps1 -Database itxinfei-housekeeping_orders_1 -WhatIf
#>
[CmdletBinding()]
param(
    [string]$Database = 'itxinfei-housekeeping_orders_0',
    [string]$MySqlHost = '192.168.20.88',
    [string]$EsHost = '192.168.20.88',
    [string]$MySqlExe = 'C:\Program Files\MySQL\MySQL Server 8.0\bin\mysql.exe',
    [switch]$WhatIf
)

$ErrorActionPreference = 'Stop'
$index = 'orders_seize'

$mapping = @'
{"settings":{"number_of_shards":1,"number_of_replicas":0},
"mappings":{"properties":{
"id":{"type":"long"},"city_code":{"type":"keyword"},"serve_type_id":{"type":"long"},
"serve_type_name":{"type":"text"},"serve_item_id":{"type":"long"},"serve_item_name":{"type":"text"},
"serve_item_img":{"type":"keyword","index":false},"serve_address":{"type":"text"},
"serve_time":{"type":"integer"},"location":{"type":"geo_point"},
"serve_start_time":{"type":"date","format":"yyyy-MM-dd HH:mm:ss"},
"pur_num":{"type":"integer"},"key_words":{"type":"text"},"orders_amount":{"type":"double"}}}}
'@

# 建索引（已存在会返回 400 resource_already_exists_exception，忽略）
try {
    Invoke-RestMethod -Uri "http://${EsHost}:9200/$index" -Method Put -Body $mapping `
        -ContentType 'application/json; charset=utf-8' -TimeoutSec 15 | Out-Null
    Write-Host "索引 $index 已创建"
} catch {
    if ($_.ErrorDetails -and $_.ErrorDetails.Message -match 'resource_already_exists_exception') {
        Write-Host "索引 $index 已存在，复用"
    } else {
        throw
    }
}

# 读抢单池。pay_success_time / lon / lat 等表字段不随文档下发
$sql = "select id,city_code,serve_type_id,serve_type_name,serve_item_id,serve_item_name," +
       "serve_item_img,serve_address,orders_amount,serve_start_time,pur_num,lon,lat " +
       "from $Database.$index;"
$raw = & $MySqlExe "--host=$MySqlHost" '--user=itxinfei-housekeeping' '--password=123456' `
    '--default-character-set=utf8mb4' '-N' '-B' '-e' $sql 2>$null
if ($LASTEXITCODE -ne 0) { throw "读取 $Database.$index 失败" }

if (-not $raw) {
    Write-Host "$Database.$index 无数据，跳过"
    return
}

$sb = New-Object System.Text.StringBuilder
foreach ($line in $raw) {
    $c = $line -split "`t"
    $id = $c[0]
    $start = $c[9]
    # serve_time = yyMMddHH，与 OrdersSeizeSyncHandler 的推导方式一致
    $serveTime = [int]($start -replace '-', '' -replace '[: ]', '').Substring(2, 8)
    $keyWords = "$($c[3])$($c[5])$($c[7])"
    $doc = [ordered]@{
        id               = [long]$id
        city_code        = $c[1]
        serve_type_id    = [long]$c[2]
        serve_type_name  = $c[3]
        serve_item_id    = [long]$c[4]
        serve_item_name  = $c[5]
        serve_address    = $c[7]
        orders_amount    = [double]$c[8]
        serve_start_time = $start
        serve_time       = $serveTime
        pur_num          = [int]$c[10]
        key_words        = $keyWords
        location         = [ordered]@{ lon = [double]$c[11]; lat = [double]$c[12] }
    }
    if ($c[6] -and $c[6] -ne 'NULL') { $doc.serve_item_img = $c[6] }

    [void]$sb.AppendLine((ConvertTo-Json -InputObject ([ordered]@{ index = [ordered]@{ _index = $index; _id = $id } }) -Compress))
    [void]$sb.AppendLine((ConvertTo-Json -InputObject $doc -Compress -Depth 5))
}

if ($WhatIf) {
    Write-Host ($sb.ToString())
    return
}

$tmp = Join-Path $env:TEMP 'orders_seize_sync.ndjson'
[IO.File]::WriteAllText($tmp, $sb.ToString(), (New-Object System.Text.UTF8Encoding($false)))
$resp = Invoke-RestMethod -Uri "http://${EsHost}:9200/_bulk?refresh=true" -Method Post `
    -Body (Get-Content -LiteralPath $tmp -Raw) -ContentType 'application/x-ndjson' -TimeoutSec 30
if ($resp.errors) { throw '部分文档写入失败，检查 ES 日志' }

$count = (Invoke-RestMethod -Uri "http://${EsHost}:9200/$index/_count" -TimeoutSec 10).count
Write-Host "同步完成：$($raw.Count) 行 -> 索引共 $count 条文档"

param(
    [string]$Version = "",
    [switch]$SkipBuild,
    [string]$JdkHome = "",
    [string]$MavenHome = "",
    [string[]]$Only = @(),
    [switch]$NoZip
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$releaseRoot = Join-Path $repoRoot "release"

# 服务清单：名称、构建产物、配置源、端口
$services = @(
    @{ Name = "xfjz-gateway";         Jar = "xfjz-gateway\target\xfjz-gateway.jar";                            Cfg = "xfjz-gateway\src\main\resources\application.yml";              Port = 11500 },
    @{ Name = "xfjz-customer";        Jar = "xfjz-customer\target\xfjz-customer.jar";                          Cfg = "xfjz-customer\src\main\resources\application.yml";             Port = 11502 },
    @{ Name = "xfjz-publics";         Jar = "xfjz-publics\target\xfjz-publics.jar";                            Cfg = "xfjz-publics\src\main\resources\application.yml";              Port = 11503 },
    @{ Name = "xfjz-orders-manager";  Jar = "xfjz-orders\xfjz-orders-manager\target\xfjz-orders-manager.jar";  Cfg = "xfjz-orders\xfjz-orders-manager\src\main\resources\application.yml";  Port = 11504 },
    @{ Name = "xfjz-trade";           Jar = "xfjz-trade\target\xfjz-trade.jar";                                Cfg = "xfjz-trade\src\main\resources\application.yml";                Port = 11505 },
    @{ Name = "xfjz-orders-seize";    Jar = "xfjz-orders\xfjz-orders-seize\target\xfjz-orders-seize.jar";      Cfg = "xfjz-orders\xfjz-orders-seize\src\main\resources\application.yml";    Port = 11506 },
    @{ Name = "xfjz-orders-dispatch"; Jar = "xfjz-orders\xfjz-orders-dispatch\target\xfjz-orders-dispatch.jar"; Cfg = "xfjz-orders\xfjz-orders-dispatch\src\main\resources\application.yml"; Port = 11507 },
    @{ Name = "xfjz-orders-history";  Jar = "xfjz-orders\xfjz-orders-history\target\xfjz-orders-history.jar";  Cfg = "xfjz-orders\xfjz-orders-history\src\main\resources\application.yml";  Port = 11508 },
    @{ Name = "xfjz-foundations";     Jar = "xfjz-foundations\target\xfjz-foundations.jar";                    Cfg = "xfjz-foundations\src\main\resources\application.yml";           Port = 11509 },
    @{ Name = "xfjz-market";          Jar = "xfjz-market\target\xfjz-market.jar";                              Cfg = "xfjz-market\src\main\resources\application.yml";                Port = 11510 }
)

if (-not $SkipBuild) {
    $buildArgs = @("-SkipApp")
    if ($JdkHome) { $buildArgs += @("-JdkHome", $JdkHome) }
    if ($MavenHome) { $buildArgs += @("-MavenHome", $MavenHome) }
    & (Join-Path $PSScriptRoot "build.ps1") @buildArgs
}

if (-not $Version) {
    $pom = [System.IO.File]::ReadAllText((Join-Path $repoRoot "pom.xml"))
    $m = [regex]::Match($pom, "<version>([^<]+)</version>")
    if ($m.Success) { $Version = $m.Groups[1].Value } else { $Version = Get-Date -Format "yyyyMMdd-HHmm" }
}

$targetServices = if ($Only.Count -gt 0) {
    $services | Where-Object { $Only -contains $_.Name }
} else {
    $services
}
if (-not $targetServices) { throw "未匹配到服务：$($Only -join ', ')" }

foreach ($s in $targetServices) {
    $jarPath = Join-Path $repoRoot $s.Jar
    if (-not (Test-Path -LiteralPath $jarPath)) { throw "缺少构建产物：$($s.Jar)" }
    $cfgPath = Join-Path $repoRoot $s.Cfg
    if (-not (Test-Path -LiteralPath $cfgPath)) { throw "缺少配置文件：$($s.Cfg)" }
}

Write-Host "打包版本：$Version" -ForegroundColor Cyan
$stage = Join-Path $releaseRoot "xfjz-$Version"
if (Test-Path -LiteralPath $stage) { Remove-Item -LiteralPath $stage -Recurse -Force }

foreach ($dir in @("app", "web", "sql", "docs", "bin", "logs")) {
    New-Item -ItemType Directory -Path (Join-Path $stage $dir) -Force | Out-Null
}

foreach ($s in $targetServices) {
    Copy-Item -LiteralPath (Join-Path $repoRoot $s.Jar) -Destination (Join-Path $stage ("app\" + $s.Name + ".jar"))
    $cfgDir = Join-Path $stage ("config\" + $s.Name)
    New-Item -ItemType Directory -Path $cfgDir -Force | Out-Null
    Copy-Item -LiteralPath (Join-Path $repoRoot $s.Cfg) -Destination (Join-Path $cfgDir "application.yml")
}

$adminDist = Join-Path $repoRoot "xfjz-admin-vue3\dist"
if (Test-Path -LiteralPath (Join-Path $adminDist "index.html")) {
    Copy-Item -Path (Join-Path $adminDist "*") -Destination (Join-Path $stage "web\admin") -Recurse -Force
} else {
    Write-Host "未找到管理端产物，跳过 web\admin" -ForegroundColor Yellow
}

foreach ($h5 in @("xfjz-app-uniapp\unpackage\dist\build\h5", "xfjz-app-uniapp\dist\build\h5")) {
    $h5Path = Join-Path $repoRoot $h5
    if (Test-Path -LiteralPath (Join-Path $h5Path "index.html")) {
        Copy-Item -Path (Join-Path $h5Path "*") -Destination (Join-Path $stage "web\app-h5") -Recurse -Force
        break
    }
}

Get-ChildItem -LiteralPath (Join-Path $repoRoot "sql") -File -Filter "*.sql" |
    Where-Object { $_.Name -notmatch "backup" } |
    ForEach-Object { Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $stage "sql") }

Get-ChildItem -LiteralPath (Join-Path $repoRoot "docs") -File -Filter "*.md" |
    ForEach-Object { Copy-Item -LiteralPath $_.FullName -Destination (Join-Path $stage "docs") }

foreach ($f in @("README.md", "LICENSE", "NOTICE", "CONTRIBUTING.md")) {
    $src = Join-Path $repoRoot $f
    if (Test-Path -LiteralPath $src) { Copy-Item -LiteralPath $src -Destination (Join-Path $stage $f) }
}

$serviceTable = ($targetServices | ForEach-Object { "    @{ Name = `"$($_.Name)`"; Port = $($_.Port) }" }) -join ",`r`n"

$startPs1 = @"
param(
    [string]`$Service = "all",
    [string]`$JavaHome = "",
    [string]`$Profile = ""
)
`$ErrorActionPreference = "Stop"
`$root = Split-Path -Parent `$PSScriptRoot
`$services = @(
$serviceTable
)
if (-not `$JavaHome) { `$JavaHome = `$env:JAVA_HOME }
if (-not `$JavaHome -or -not (Test-Path (Join-Path `$JavaHome "bin\java.exe"))) { throw "请设置 JAVA_HOME，或用 -JavaHome 指定 JDK 目录" }
`$java = Join-Path `$JavaHome "bin\java.exe"
`$targets = if (`$Service -eq "all") { `$services } else { `$services | Where-Object { `$_.Name -eq `$Service } }
if (-not `$targets) { throw "未知服务：`$Service" }
New-Item -ItemType Directory -Path (Join-Path `$root "logs") -Force | Out-Null
foreach (`$s in `$targets) {
    `$jar = Join-Path `$root ("app\" + `$s.Name + ".jar")
    if (-not (Test-Path -LiteralPath `$jar)) { throw "缺少 `$(`$s.Name) 的 JAR：`$jar" }
    `$launchArgs = @("-jar", `$jar, "--spring.config.additional-location=optional:file:./config/" + `$s.Name + "/")
    if (`$Profile) { `$launchArgs += "--spring.profiles.active=`$Profile" }
    `$log = Join-Path `$root ("logs\" + `$s.Name + ".log")
    Start-Process -FilePath `$java -ArgumentList `$launchArgs -WorkingDirectory `$root -RedirectStandardOutput `$log -RedirectStandardError ("`$log.err")
    Write-Host "已启动 `$(`$s.Name)（端口 `$(`$s.Port)），日志 logs\$($s.Name).log" -ForegroundColor Green
}
"@
Set-Content -LiteralPath (Join-Path $stage "bin\start.ps1") -Value $startPs1 -Encoding UTF8

$stopPs1 = @"
param([string]`$Service = "all")
`$ErrorActionPreference = "Stop"
`$services = @(
$serviceTable
)
`$targets = if (`$Service -eq "all") { `$services } else { `$services | Where-Object { `$_.Name -eq `$Service } }
if (-not `$targets) { throw "未知服务：`$Service" }
foreach (`$s in `$targets) {
    `$conns = @(Get-NetTCPConnection -LocalPort `$s.Port -State Listen -ErrorAction SilentlyContinue)
    if (-not `$conns) { Write-Host "`$(`$s.Name) 未在端口 `$(`$s.Port) 监听" -ForegroundColor Yellow; continue }
    foreach (`$pidValue in (`$conns | Select-Object -ExpandProperty OwningProcess -Unique)) {
        Stop-Process -Id `$pidValue -Force
        Write-Host "已停止 `$(`$s.Name)（PID `$pidValue）" -ForegroundColor Green
    }
}
"@
Set-Content -LiteralPath (Join-Path $stage "bin\stop.ps1") -Value $stopPs1 -Encoding UTF8

$startBat = @'
@echo off
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0start.ps1" %*
'@
Set-Content -LiteralPath (Join-Path $stage "bin\start.bat") -Value $startBat -Encoding ASCII

$stopBat = @'
@echo off
setlocal
powershell -NoProfile -ExecutionPolicy Bypass -File "%~dp0stop.ps1" %*
'@
Set-Content -LiteralPath (Join-Path $stage "bin\stop.bat") -Value $stopBat -Encoding ASCII

$manifest = @"
# 心飞家政 xfjz 部署包 v$Version

## 目录

- ``app/``：10 个可启动服务 JAR（gateway、customer、publics、foundations、market、trade、orders-manager、orders-seize、orders-dispatch、orders-history）
- ``config/<服务名>/application.yml``：外置配置，优先级高于 JAR 内配置
- ``web/admin/``：机构端 / 平台后台静态产物
- ``web/app-h5/``：用户端 H5 产物（如存在）
- ``sql/``：建库与业务表脚本，按文件名顺序导入
- ``docs/``：环境与部署手册
- ``bin/``：``start.ps1`` / ``stop.ps1``，也可用 ``start.bat``、``stop.bat``

## 启动

```powershell
# 全部服务（按网关到业务的顺序启动）
.\bin\start.ps1 -JavaHome "C:\Program Files\Java\jdk-25"

# 单个服务
.\bin\start.ps1 -Service xfjz-customer -JavaHome "C:\Program Files\Java\jdk-25"

# 停止
.\bin\stop.ps1
```

服务端口：网关 11500，业务服务 11502~11510，日志在 ``logs/``。

## 部署前

按 ``docs/环境与部署手册.md`` 准备 MySQL、Redis、Nacos、RabbitMQ、Elasticsearch、Canal、XXL-JOB，并修改 ``config/<服务名>/application.yml`` 中的连接信息与注册中心地址。数据库密码等敏感配置不要写进仓库。
"@
Set-Content -LiteralPath (Join-Path $stage "DEPLOY.md") -Value $manifest -Encoding UTF8

$commit = (& git -C $repoRoot rev-parse --short HEAD 2>$null)
$versionText = @(
    "version=$Version",
    "commit=$commit",
    "built_at=$(Get-Date -Format 'yyyy-MM-dd HH:mm:ss')",
    "jdk=$(if ($JdkHome) { $JdkHome } else { $env:JAVA_HOME })",
    "node=$(node --version 2>$null)",
    ("services=" + (($targetServices | ForEach-Object { $_.Name }) -join ','))
)
Set-Content -LiteralPath (Join-Path $stage "VERSION.txt") -Value $versionText -Encoding UTF8

if ($NoZip) {
    Write-Host "已生成未压缩目录：$stage" -ForegroundColor Green
    return
}

$zip = Join-Path $releaseRoot ("xfjz-" + $Version + ".zip")
if (Test-Path -LiteralPath $zip) { Remove-Item -LiteralPath $zip -Force }
Compress-Archive -LiteralPath $stage -DestinationPath $zip -CompressionLevel Optimal
Write-Host "部署包：$zip" -ForegroundColor Green
Write-Host ("大小：{0:N1} MB" -f ((Get-Item $zip).Length / 1MB)) -ForegroundColor Green
Remove-Item -LiteralPath $stage -Recurse -Force

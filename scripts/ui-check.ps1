param(
    [switch]$Build,
    [string]$AuditScript = "",
    [string]$Python = "python"
)

# 样式巡检一键入口：体检分 + lint 告警 + 语法校验。
# 为什么要有：audit / stylelint / sass 三条工具来自三套东西，每次手敲容易漏跑其中一条，
# 漏跑的那条就是下次回归的坑。这里串成一条命令，跑完给结论。

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$adminRoot = Join-Path $repoRoot "itxinfei-housekeeping-admin-vue3"
$appRoot = Join-Path $repoRoot "itxinfei-housekeeping-app-uniapp"

if (-not $AuditScript) {
    $AuditScript = Join-Path $env:USERPROFILE ".aiglobal\ui-kit\audit.py"
}
if (-not (Test-Path -LiteralPath $AuditScript)) {
    throw "找不到巡检脚本：$AuditScript；可用 -AuditScript 指定"
}

$fail = @()

Write-Host "== 1/3 体检（裸色 / 裸 px / 内联 / 深探 / !important / 坏字体 / 守卫）" -ForegroundColor Cyan
& $Python $AuditScript --scan $repoRoot
if ($LASTEXITCODE -ne 0) { $fail += "体检脚本退出码 $LASTEXITCODE" }

Write-Host "`n== 2/3 后台 stylelint（只看 error，warning 是存量基线）" -ForegroundColor Cyan
Push-Location $adminRoot
try {
    $lintJson = & npx stylelint "src/**/*.{vue,less}" --formatter json 2>$null
    $parsed = $lintJson | ConvertFrom-Json
    $errs = ($parsed | ForEach-Object { $_.warnings } | Where-Object { $_.severity -eq "error" }).Count
    $warns = ($parsed | ForEach-Object { $_.warnings } | Where-Object { $_.severity -eq "warning" }).Count
    Write-Host ("error {0} / warning {1}" -f $errs, $warns)
    if ($errs -gt 0) { $fail += "stylelint 有 $errs 条 error" }
} finally { Pop-Location }

Write-Host "`n== 3/3 小程序 scss 语法（项目无 CLI 构建链，用 sass 兜住语法级）" -ForegroundColor Cyan
Push-Location $appRoot
try {
    $tmp = Join-Path $env:TEMP "itxinfei-housekeeping_app_syntax.css"
    $bad = 0
    Get-ChildItem -Recurse -Include *.scss -File |
        Where-Object { $_.FullName -notmatch "node_modules|unpackage|uni_modules" } |
        ForEach-Object {
            # 含 @ 别名的 import（如 uni.scss 的 @import '@/uni_modules/...'）sass 解析不了，
            # 这类文件不是样式实现、只是变量入口，跳过而不是当失败
            if ((Get-Content -LiteralPath $_.FullName -Raw) -match "@import\s+'@/") {
                Write-Host ("跳过（含 @ 别名引入）：" + $_.Name)
                return
            }
            & npx sass $_.FullName --no-source-map --style compressed $tmp 2>$null | Out-Null
            if ($LASTEXITCODE -ne 0) {
                Write-Host ("语法失败：" + $_.FullName) -ForegroundColor Red
                $bad++
            }
        }
    Write-Host "校验完成，失败 $bad 个"
    if ($bad -gt 0) { $fail += "小程序端 $bad 个 scss 编译失败" }
} finally { Pop-Location }

if ($Build) {
    Write-Host "`n== 附加：后台构建（build:mock）" -ForegroundColor Cyan
    Push-Location $adminRoot
    try {
        & npm run build:mock
        if ($LASTEXITCODE -ne 0) { $fail += "build:mock 退出码 $LASTEXITCODE" }
    } finally { Pop-Location }
}

Write-Host ""
if ($fail.Count -eq 0) {
    Write-Host "结论：三项全过" -ForegroundColor Green
} else {
    Write-Host ("结论：有 {0} 项不通过" -f $fail.Count) -ForegroundColor Red
    $fail | ForEach-Object { Write-Host ("  - " + $_) -ForegroundColor Red }
    exit 1
}

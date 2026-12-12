<#
.SYNOPSIS
    自动创建 / 更新 Gitee 发行版（Release），对应 docs/发版与发行流程.md 第四节第 5 步。

.DESCRIPTION
    读取根 pom.xml 的版本号与 CHANGELOG.md 对应版本的说明，调用 Gitee OpenAPI v5：
      - 发行版不存在：POST /repos/{owner}/{repo}/releases 创建
      - 已存在同 tag：PATCH /releases/{id} 更新标题与说明（幂等，重复执行安全）
    执行前会校验 tag 是否存在、是否已推送到远端。

    Token 获取顺序：环境变量 GITEE_TOKEN → 仓库内 .gitee\token 文件（已在 .gitignore 中忽略）。
    只打印用户名与发行版链接，不打印 token。

.PARAMETER Version
    版本号，默认取根 pom.xml 的 <version>。

.PARAMETER Tag
    标签名，默认 v<Version>。

.PARAMETER Title
    发行版标题，默认「心飞家政 itxinfei-housekeeping v<Version>」。

.PARAMETER NotesFile
    发行说明的 Markdown 文件，默认从 CHANGELOG.md 抽取 [Version] 段落。

.PARAMETER Upload
    可选，要作为附件上传的文件路径（Gitee 单附件体积有限，默认不上传构建产物）。

.PARAMETER DryRun
    只打印将要提交的内容，不调用写接口。

.EXAMPLE
    pwsh -File scripts/release.ps1 -DryRun

.EXAMPLE
    $env:GITEE_TOKEN = "<私人令牌>"; pwsh -File scripts/release.ps1
#>
param(
    [string]$Version,
    [string]$Tag,
    [string]$Title,
    [string]$NotesFile = '',
    [string[]]$Upload = @(),
    [switch]$DryRun
)

$ErrorActionPreference = 'Stop'

$repoRoot = Split-Path -Parent $PSScriptRoot

function Write-Step($msg) { Write-Host "==> $msg" -ForegroundColor Cyan }
function Write-Ok($msg) { Write-Host "    $msg" -ForegroundColor Green }
function Write-Warn2($msg) { Write-Host "    $msg" -ForegroundColor Yellow }

# ---------- 1. 版本号与标签 ----------
$pomPath = Join-Path $repoRoot 'pom.xml'
if (-not (Test-Path -LiteralPath $pomPath)) { throw "找不到根 pom.xml：$pomPath" }

if (-not $Version) {
    $pomText = [System.IO.File]::ReadAllText($pomPath)
    $m = [regex]::Match($pomText, '<version>(.*?)</version>')
    if (-not $m.Success) { throw '无法从根 pom.xml 解析 <version>' }
    $Version = $m.Groups[1].Value.Trim()
}
if ($Version -match 'SNAPSHOT') { throw "版本号仍是开发号 $Version，先把版本收敛为正式号再发版（见 docs/发版与发行流程.md）" }
if (-not $Tag) { $Tag = "v$Version" }
if (-not $Title) { $Title = "心飞家政 itxinfei-housekeeping v$Version" }

Write-Step "版本 $Version，标签 $Tag"

# ---------- 2. 仓库坐标 ----------
$remote = (git -C $repoRoot remote get-url origin).Trim()
$m = [regex]::Match($remote, '(?:gitee\.com[:/])(?<owner>[^/]+)/(?<repo>[^/]+?)(?:\.git)?$')
if (-not $m.Success) { throw "无法从 origin 解析 Gitee 仓库坐标：$remote" }
$owner = $m.Groups['owner'].Value
$repo = $m.Groups['repo'].Value
Write-Step "仓库 $owner/$repo"

# ---------- 3. 标签校验 ----------
$localTag = git -C $repoRoot tag -l $Tag
if (-not $localTag) { throw "本地不存在标签 $Tag，先执行：git tag -a $Tag -m `"$Title`"" }

$remoteTags = git -C $repoRoot ls-remote --tags origin "refs/tags/$Tag"
if (-not $remoteTags) { throw "标签 $Tag 尚未推送到远端，先执行：git push origin $Tag" }
Write-Ok "标签已在本地与远端存在"

# ---------- 4. 发行说明 ----------
if (-not $NotesFile) {
    $changelog = Join-Path $repoRoot 'CHANGELOG.md'
    if (-not (Test-Path -LiteralPath $changelog)) { throw '找不到 CHANGELOG.md，请用 -NotesFile 指定发行说明' }
    $text = [System.IO.File]::ReadAllText($changelog)
    $pattern = "(?ms)^##\s*\[$([regex]::Escape($Version))\][^\r\n]*\r?\n(.*?)(?=^##\s*\[|\z)"
    $m = [regex]::Match($text, $pattern)
    if (-not $m.Success) { throw "CHANGELOG.md 中没有 [$Version] 段落，先补齐再发版" }
    $body = $m.Groups[1].Value.Trim()
} else {
    $path = if ([System.IO.Path]::IsPathRooted($NotesFile)) { $NotesFile } else { Join-Path $repoRoot $NotesFile }
    $body = [System.IO.File]::ReadAllText($path).Trim()
}
if (-not $body) { throw '发行说明为空' }
Write-Ok "发行说明 $($body.Length) 字符"

# ---------- 5. 令牌 ----------
$token = $env:GITEE_TOKEN
if (-not $token) {
    $tokenFile = Join-Path $repoRoot '.gitee\token'
    if (Test-Path -LiteralPath $tokenFile) { $token = ([System.IO.File]::ReadAllText($tokenFile)).Trim() }
}
if (-not $token) {
    if ($DryRun) {
        Write-Warn2 '未找到 GITEE_TOKEN（环境变量或 .gitee\token），DryRun 仅展示内容、不调用接口'
    } else {
        throw '缺少 Gitee 私人令牌：设置环境变量 GITEE_TOKEN，或写入 .gitee\token（不要提交到仓库）'
    }
}

$headers = @{ Authorization = "token $token" }
$apiBase = "https://gitee.com/api/v5/repos/$owner/$repo"

# ---------- 6. 查是否已有同 tag 的发行版 ----------
$existing = $null
if ($token) {
    Write-Step '查询现有发行版'
    try {
        $list = Invoke-RestMethod -Uri "$apiBase/releases?page=1&per_page=100" -Headers $headers -TimeoutSec 30
        $existing = $list | Where-Object { $_.tag_name -eq $Tag } | Select-Object -First 1
        if ($existing) { Write-Ok "已存在发行版 #$($existing.id)，将更新标题与说明" } else { Write-Ok '尚无同标签发行版，将新建' }
    } catch {
        throw "查询发行版失败：$($_.Exception.Message)"
    }
}

# ---------- 7. 组装请求 ----------
$payload = [ordered]@{
    tag_name         = $Tag
    name             = $Title
    body             = $body
    target_commitish = 'master'
    prerelease       = $false
}

if ($DryRun) {
    Write-Step 'DryRun 内容预览'
    Write-Host ($payload | ConvertTo-Json -Depth 4)
    return
}

$json = $payload | ConvertTo-Json -Depth 4
$bytes = [System.Text.Encoding]::UTF8.GetBytes($json)

if ($existing) {
    Write-Step "更新发行版 #$($existing.id)"
    $result = Invoke-RestMethod -Uri "$apiBase/releases/$($existing.id)" -Method Patch -Headers $headers `
        -ContentType 'application/json; charset=utf-8' -Body $bytes -TimeoutSec 30
} else {
    Write-Step '创建发行版'
    $result = Invoke-RestMethod -Uri "$apiBase/releases" -Method Post -Headers $headers `
        -ContentType 'application/json; charset=utf-8' -Body $bytes -TimeoutSec 30
}

$releaseUrl = if ($result.html_url) { $result.html_url } else { "https://gitee.com/$owner/$repo/releases/tag/$Tag" }
Write-Ok "发行版：$releaseUrl"
Write-Ok "标签 $($result.tag_name) / 目标 $($result.target_commitish)"

# ---------- 8. 可选附件 ----------
foreach ($file in $Upload) {
    $abs = if ([System.IO.Path]::IsPathRooted($file)) { $file } else { Join-Path $repoRoot $file }
    if (-not (Test-Path -LiteralPath $abs)) { Write-Warn2 "跳过不存在的附件：$abs"; continue }
    $sizeMB = [math]::Round((Get-Item -LiteralPath $abs).Length / 1MB, 1)
    Write-Step "上传附件 $([System.IO.Path]::GetFileName($abs))（${sizeMB}MB）"
    try {
        Invoke-RestMethod -Uri "$apiBase/releases/$($result.id)/attach_files" -Method Post -Headers $headers `
            -Form @{ file = Get-Item -LiteralPath $abs } -TimeoutSec 300 | Out-Null
        Write-Ok '上传完成'
    } catch {
        Write-Warn2 "附件上传失败（Gitee 对单附件体积有限制）：$($_.Exception.Message)"
    }
}

Write-Step '完成'
Write-Host "发行版页面：$releaseUrl" -ForegroundColor Green

param(
    [string]$JdkHome = "",
    [string]$MavenHome = "",
    [switch]$SkipBackend,
    [switch]$SkipAdmin,
    [switch]$SkipApp,
    [string]$AdminMode = "release"
)

$ErrorActionPreference = "Stop"
$repoRoot = Split-Path -Parent $PSScriptRoot
$adminRoot = Join-Path $repoRoot "itxinfei-housekeeping-admin-vue3"
$appRoot = Join-Path $repoRoot "itxinfei-housekeeping-app-uniapp"

function Assert-Exists([string]$Path, [string]$Label) {
    if (-not (Test-Path -LiteralPath $Path)) {
        throw "$Label 不存在：$Path"
    }
}

if (-not $SkipBackend) {
    Assert-Exists (Join-Path $repoRoot "pom.xml") "后端根 pom.xml"

    if (-not $JdkHome) { $JdkHome = $env:JAVA_HOME }
    if (-not $MavenHome) {
        $mvnCmd = (Get-Command mvn -ErrorAction SilentlyContinue)
        if (-not $mvnCmd) { throw "未找到 mvn，请用 -MavenHome 指定 Maven 目录" }
        $MavenHome = Split-Path -Parent (Split-Path -Parent $mvnCmd.Source)
    }
    Assert-Exists $JdkHome "JDK 目录"
    Assert-Exists (Join-Path $MavenHome "bin\mvn.cmd") "mvn.cmd"

    $env:JAVA_HOME = $JdkHome
    $env:Path = "$JdkHome\bin;$MavenHome\bin;$env:Path"

    Push-Location $repoRoot
    try {
        Write-Host "后端构建：mvn -B -DskipTests package" -ForegroundColor Cyan
        & (Join-Path $MavenHome "bin\mvn.cmd") -B -DskipTests package
        if ($LASTEXITCODE -ne 0) { throw "后端构建失败，退出码 $LASTEXITCODE" }
    } finally {
        Pop-Location
    }
    Write-Host "后端构建完成" -ForegroundColor Green
}

if (-not $SkipAdmin) {
    Assert-Exists $adminRoot "管理端目录"
    Push-Location $adminRoot
    try {
        if (-not (Test-Path -LiteralPath (Join-Path $adminRoot "node_modules"))) {
            Write-Host "管理端安装依赖：npm install" -ForegroundColor Cyan
            & npm install
            if ($LASTEXITCODE -ne 0) { throw "npm install 失败，退出码 $LASTEXITCODE" }
        }
        Write-Host "管理端构建：npm run build（mode=$AdminMode）" -ForegroundColor Cyan
        & npm run build
        if ($LASTEXITCODE -ne 0) { throw "管理端构建失败，退出码 $LASTEXITCODE" }
    } finally {
        Pop-Location
    }
    Assert-Exists (Join-Path $adminRoot "dist\index.html") "管理端产物"
    Write-Host "管理端构建完成：itxinfei-housekeeping-admin-vue3\dist" -ForegroundColor Green
}

if (-not $SkipApp) {
    $uniPlugin = Join-Path $appRoot "node_modules\@dcloudio\vite-plugin-uni"
    if (Test-Path -LiteralPath $uniPlugin) {
        Push-Location $appRoot
        try {
            Write-Host "用户端构建：npx uni build --platform h5" -ForegroundColor Cyan
            & npx uni build --platform h5
            if ($LASTEXITCODE -ne 0) { throw "用户端构建失败，退出码 $LASTEXITCODE" }
        } finally {
            Pop-Location
        }
        Write-Host "用户端构建完成" -ForegroundColor Green
    } else {
        Write-Host "跳过用户端：未安装 @dcloudio/vite-plugin-uni，请在 HBuilderX 中发行 H5" -ForegroundColor Yellow
    }
}

Write-Host "构建全部完成" -ForegroundColor Green

[CmdletBinding()]
param(
    [Parameter(Mandatory = $true)]
    [string]$JbossHome,

    [string]$JavaHome = $env:JAVA_HOME,

    [string]$JbossModulesJar
)

$ErrorActionPreference = 'Stop'

if ([string]::IsNullOrWhiteSpace($JavaHome)) {
    throw 'Informe -JavaHome ou defina JAVA_HOME com um JDK 8.'
}

$resolvedHome = (Resolve-Path -LiteralPath $JbossHome).Path
$javac = Join-Path $JavaHome 'bin\javac.exe'
$jarTool = Join-Path $JavaHome 'bin\jar.exe'
$java = Join-Path $JavaHome 'bin\java.exe'
$serverJar = Join-Path $resolvedHome 'modules\org\jboss\as\server\main\jboss-as-server-7.1.1.Final.jar'
$serverBackup = Join-Path $resolvedHome 'modules\org\jboss\as\server\main\jboss-as-server-7.1.1.Final.original.backup.jar'
$modulesTarget = Join-Path $resolvedHome 'jboss-modules.jar'
$modulesBackup = Join-Path $resolvedHome 'jboss-modules-1.1.1.GA.backup.jar'
$patchSource = Join-Path $PSScriptRoot 'src\org\jboss\as\server\DeployerChainAddHandler$RegisteredProcessor.java'

foreach ($required in @($javac, $jarTool, $java, $serverJar, $modulesTarget, $patchSource)) {
    if (-not (Test-Path -LiteralPath $required)) {
        throw "Arquivo obrigatorio nao encontrado: $required"
    }
}

if (-not [string]::IsNullOrWhiteSpace($JbossModulesJar)) {
    $resolvedModules = (Resolve-Path -LiteralPath $JbossModulesJar).Path
    $version = (& $java -jar $resolvedModules -version 2>&1 | Out-String)
    if ($version -notmatch 'JBoss Modules version 1\.1\.[5-9]') {
        throw 'O arquivo informado deve ser JBoss Modules 1.1.5.GA ou uma revisao 1.1 posterior.'
    }
    if (-not (Test-Path -LiteralPath $modulesBackup)) {
        Copy-Item -LiteralPath $modulesTarget -Destination $modulesBackup
    }
    Copy-Item -LiteralPath $resolvedModules -Destination $modulesTarget -Force
}

$currentVersion = (& $java -jar $modulesTarget -version 2>&1 | Out-String)
if ($currentVersion -notmatch 'JBoss Modules version 1\.1\.[5-9]') {
    throw 'Atualize o jboss-modules.jar para 1.1.5.GA antes de aplicar o patch.'
}

$tempRoot = [IO.Path]::GetFullPath([IO.Path]::GetTempPath())
$temp = Join-Path $tempRoot ('jboss-as7-java8-' + [guid]::NewGuid().ToString('N'))
$classes = Join-Path $temp 'classes'
$patchedJar = Join-Path $temp 'jboss-as-server-7.1.1.Final.jar'

try {
    New-Item -ItemType Directory -Path $classes -Force | Out-Null
    & $javac -source 1.7 -target 1.7 -encoding UTF-8 -cp $serverJar -d $classes $patchSource
    if ($LASTEXITCODE -ne 0) {
        throw 'Falha ao compilar a classe de compatibilidade.'
    }

    Copy-Item -LiteralPath $serverJar -Destination $patchedJar
    Push-Location $classes
    try {
        & $jarTool uf $patchedJar 'org/jboss/as/server/DeployerChainAddHandler$RegisteredProcessor.class'
        if ($LASTEXITCODE -ne 0) {
            throw 'Falha ao atualizar o JAR do servidor.'
        }
    } finally {
        Pop-Location
    }

    if (-not (Test-Path -LiteralPath $serverBackup)) {
        Copy-Item -LiteralPath $serverJar -Destination $serverBackup
    }
    Copy-Item -LiteralPath $patchedJar -Destination $serverJar -Force
    Write-Output 'Compatibilidade Java 8 aplicada ao JBoss AS 7.1.1.Final.'
    Write-Output "Backup do servidor: $serverBackup"
    if (Test-Path -LiteralPath $modulesBackup) {
        Write-Output "Backup do JBoss Modules: $modulesBackup"
    }
} finally {
    if (Test-Path -LiteralPath $temp) {
        $resolvedTemp = (Resolve-Path -LiteralPath $temp).Path
        if (-not $resolvedTemp.StartsWith($tempRoot, [StringComparison]::OrdinalIgnoreCase)) {
            throw 'O diretorio temporario saiu da raiz temporaria esperada.'
        }
        Remove-Item -LiteralPath $resolvedTemp -Recurse -Force
    }
}

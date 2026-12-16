[CmdletBinding()]
param(
    [string]$Server = '47.103.120.114',
    [string]$SshUser = 'root',
    [string]$RemoteRoot = '/opt/docker'
)

$ErrorActionPreference = 'Stop'
if ($RemoteRoot -notmatch '^/[A-Za-z0-9._/-]+$') { throw 'RemoteRoot 只能包含路径字符。' }
$usePasswordVariable = -not [string]::IsNullOrWhiteSpace($env:HOMEHUB_SSH_PASSWORD)
if ($usePasswordVariable -and -not (Get-Module -ListAvailable -Name Posh-SSH)) {
    throw '设置了 HOMEHUB_SSH_PASSWORD；请先运行 Install-Module Posh-SSH -Scope CurrentUser。'
}
$repoRoot = (Resolve-Path (Join-Path $PSScriptRoot '..')).Path
$releaseId = Get-Date -Format 'yyyyMMdd-HHmmss'
$archivePath = Join-Path $env:TEMP "homehub-release-$releaseId.tar.gz"
$remoteArchive = "$RemoteRoot/backups/homehub-release-$releaseId.tar.gz"
$sshTarget = "$SshUser@$Server"

Push-Location (Join-Path $repoRoot 'server-java')
try {
    & mvn -DskipTests package
    if ($LASTEXITCODE -ne 0) { throw 'Java 后端打包失败。' }
} finally {
    Pop-Location
}

Push-Location (Join-Path $repoRoot 'video-client')
try {
    & npm run build
    if ($LASTEXITCODE -ne 0) { throw '视频前端构建失败。' }
} finally {
    Pop-Location
}

& tar -czf $archivePath -C $repoRoot 'server-java/target/homehub-0.0.1-SNAPSHOT.jar' 'video-client/dist' 'SQL/migrate_dinner_to_homehub.sql'
if ($LASTEXITCODE -ne 0) { throw '部署文件打包失败。' }

$remoteScript = @'
set -Eeuo pipefail
release_id="$1"
root="$2"
archive="$root/backups/homehub-release-$release_id.tar.gz"
stage="$root/backups/homehub-release-$release_id"
compose="$root/compose.yaml"
java_compose="$root/javaserver/compose.yaml"
java_image_backup="javaserver:pre-deploy-$release_id"
video_image_backup="homehub-video-frontend:pre-deploy-$release_id"

mkdir -p "$stage"
tar -xzf "$archive" -C "$stage"
test -s "$stage/server-java/target/homehub-0.0.1-SNAPSHOT.jar"
test -s "$stage/video-client/dist/index.html"

# Requires the one-time dinner -> homehub migration; never migrates on routine deploys.
docker exec mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -Nse "SHOW TABLES FROM homehub"' 2>/dev/null | grep -qx meal_users
docker exec mysql sh -c 'mysql -uroot -p"$MYSQL_ROOT_PASSWORD" -Nse "SHOW TABLES FROM homehub"' 2>/dev/null | grep -qx video_users

cp "$java_compose" "$root/backups/javaserver-compose-before-$release_id.yaml"
docker tag javaserver:latest "$java_image_backup"
docker tag homehub-video-frontend:latest "$video_image_backup"
sed -i 's|/dinner?useSSL|/homehub?useSSL|' "$java_compose"

restore_backend_if_needed() {
  if docker inspect javaserver >/dev/null 2>&1; then
    running="$(docker inspect -f '{{.State.Running}}' javaserver)"
    if [ "$running" != true ]; then docker start javaserver >/dev/null 2>&1 || true; fi
  fi
}
trap restore_backend_if_needed EXIT

docker stop javaserver >/dev/null
docker cp "$stage/server-java/target/homehub-0.0.1-SNAPSHOT.jar" javaserver:/app/app.jar
docker commit javaserver javaserver:latest >/dev/null
docker cp "$stage/video-client/dist/." homehub-video-frontend:/usr/share/nginx/html/video/
docker commit homehub-video-frontend homehub-video-frontend:latest >/dev/null
docker compose -f "$compose" up -d --no-deps --force-recreate javaserver homehub-video-frontend

ready=false
for _ in $(seq 1 30); do
  page_status="$(curl -ks -o /dev/null -w '%{http_code}' https://qianzhipeng.online/video/ || true)"
  api_status="$(curl -ks -o /dev/null -w '%{http_code}' -X POST https://qianzhipeng.online/homehub/api/video/user/login -H 'Content-Type: application/json' --data '{"username":"deploy-check","password":"invalid"}' || true)"
  if [ "$page_status" = 200 ] && [ "$api_status" = 400 ]; then ready=true; break; fi
  sleep 2
done
if [ "$ready" != true ]; then
  docker logs --tail 60 javaserver >&2 || true
  echo '发布后健康检查失败。旧镜像备份已保留。' >&2
  exit 1
fi

trap - EXIT
echo "发布成功：video page HTTP $page_status，video login route HTTP $api_status。"
echo "回滚镜像：$java_image_backup 和 $video_image_backup"
'@

Write-Host '通过 SSH 更新服务器后端和视频前端...'
if ($usePasswordVariable) {
    Import-Module Posh-SSH -ErrorAction Stop
    $securePassword = ConvertTo-SecureString $env:HOMEHUB_SSH_PASSWORD -AsPlainText -Force
    $credential = [System.Management.Automation.PSCredential]::new($SshUser, $securePassword)
    $sshSession = $null
    try {
        Set-SCPItem -ComputerName $Server -Credential $credential -Path $archivePath -Destination "$RemoteRoot/backups" -AcceptKey -ErrorAction Stop
        $sshSession = New-SSHSession -ComputerName $Server -Credential $credential -AcceptKey -ErrorAction Stop
        $encodedRemoteScript = [Convert]::ToBase64String([Text.Encoding]::UTF8.GetBytes($remoteScript))
        $remoteCommand = "printf '%s' '$encodedRemoteScript' | base64 -d | bash -s -- $releaseId $RemoteRoot"
        $result = Invoke-SSHCommand -SessionId $sshSession.SessionId -Command $remoteCommand -TimeOut 3600 -ErrorAction Stop
        if ($result.ExitStatus -ne 0) {
            if ($result.Output) { $result.Output | ForEach-Object { Write-Host $_ } }
            if ($result.Error) { $result.Error | ForEach-Object { Write-Host $_ } }
            throw '服务器部署或健康检查失败；服务器备份镜像已保留。'
        }
        if ($result.Output) { $result.Output | ForEach-Object { Write-Host $_ } }
        # Docker Compose writes its progress display to stderr even on success.
        # Posh-SSH reports that stream as Error, so display it without treating
        # it as a PowerShell error when the remote exit status is zero.
        if ($result.Error) { $result.Error | ForEach-Object { Write-Host $_ } }
    } finally {
        if ($sshSession) { Remove-SSHSession -SessionId $sshSession.SessionId | Out-Null }
        Remove-Variable securePassword, credential -ErrorAction SilentlyContinue
    }
} else {
    Write-Host "上传发布包到 $sshTarget （可使用 SSH 密钥，或由 SSH 提示输入密码）..."
    & scp -o StrictHostKeyChecking=accept-new $archivePath "${sshTarget}:$remoteArchive"
    if ($LASTEXITCODE -ne 0) { throw '上传发布包失败。' }
    $remoteScript | & ssh -tt -o StrictHostKeyChecking=accept-new $sshTarget "bash -s -- $releaseId $RemoteRoot"
    if ($LASTEXITCODE -ne 0) { throw '服务器部署或健康检查失败；服务器备份镜像已保留。' }
}

Remove-Item -LiteralPath $archivePath -Force
Write-Host '部署完成。数据库迁移脚本是一次性操作，本脚本不会重复迁移数据库。'

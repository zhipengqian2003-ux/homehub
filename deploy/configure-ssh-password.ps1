$ErrorActionPreference = 'Stop'
$securePassword = Read-Host '输入服务器 SSH 密码（输入内容不会显示）' -AsSecureString
$passwordPointer = [Runtime.InteropServices.Marshal]::SecureStringToBSTR($securePassword)

try {
    $plainPassword = [Runtime.InteropServices.Marshal]::PtrToStringBSTR($passwordPointer)
    [Environment]::SetEnvironmentVariable('HOMEHUB_SSH_PASSWORD', $plainPassword, 'User')
    $env:HOMEHUB_SSH_PASSWORD = $plainPassword
    Write-Host '已配置 HOMEHUB_SSH_PASSWORD。当前 PowerShell 可立即部署；新开的 PowerShell 也会自动读取。'
} finally {
    [Runtime.InteropServices.Marshal]::ZeroFreeBSTR($passwordPointer)
    Remove-Variable plainPassword, securePassword -ErrorAction SilentlyContinue
}

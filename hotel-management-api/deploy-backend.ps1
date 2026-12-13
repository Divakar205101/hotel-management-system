# deploy-backend.ps1
# Build and deploy the Hotel Management Spring Boot JAR to Amazon Linux EC2.
# Edit the configuration section before running.

$ErrorActionPreference = "Stop"

# -------------------- CONFIGURATION --------------------
$PemFile       = "D:\Downloads\ec2-testing.pem"
$Ec2Host       = "ec2-user@16.171.145.42"
$ProjectPath   = "C:\Users\divakar\OneDrive\Documents\HotelManagementSystem\hotel-management-api"
$JarName       = "hotel-management-system.jar"
$RemoteAppDir  = "/opt/hotel-management"
$ServiceName   = "hotel-management"
$JavaPath      = "/usr/bin/java"

# Restore the Base64 signing key configured for this test deployment.
$JwtSecretKey  = "MDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZWYwMTIzNDU2Nzg5YWJjZGVmMDEyMzQ1Njc4OWFiY2RlZjAxMjM0NTY3ODlhYmNkZGVm"

# RDS master username shown in the AWS console.
$DbUsername    = "admin"

# Load application-ec2.properties.
$SpringProfile = "ec2"
# -------------------------------------------------------

function Stop-Deployment([string]$Message) {
    Write-Host "`nERROR: $Message" -ForegroundColor Red
    exit 1
}

$Mvn = Get-Command mvn -ErrorAction SilentlyContinue
$Ssh = Get-Command ssh -ErrorAction SilentlyContinue
$Scp = Get-Command scp -ErrorAction SilentlyContinue

if (-not $Mvn) { Stop-Deployment "Maven (mvn) was not found. Install/configure Maven or use your Maven wrapper." }
if (-not $Ssh -or -not $Scp) { Stop-Deployment "Windows OpenSSH client (ssh/scp) was not found." }
if (-not (Test-Path $PemFile)) { Stop-Deployment "PEM file not found: $PemFile" }
if (-not (Test-Path (Join-Path $ProjectPath "pom.xml"))) { Stop-Deployment "pom.xml not found under: $ProjectPath" }
if (-not (Test-Path (Join-Path $ProjectPath "hotel-management.env"))) { Stop-Deployment "Local deployment env file not found under the backend project." }
if (-not (Test-Path (Join-Path $ProjectPath "src\main\resources\application-ec2.properties"))) {
  Stop-Deployment "application-ec2.properties not found under the project resources directory."
}

$LocalJar = Join-Path $ProjectPath "target\$JarName"
$RemoteJar = "$RemoteAppDir/$JarName"
$RemoteUploadJar = "/home/ec2-user/$JarName.upload"
$LocalEnvConfig = Join-Path $ProjectPath "hotel-management.env"
$LocalEnvFile = Join-Path $env:TEMP "hotel-management.env"
$RemoteEnvUpload = "/home/ec2-user/hotel-management.env.upload"
$RemoteScriptLocal = Join-Path $env:TEMP "hotel-management-deploy-remote.sh"
$RemoteScriptPath = "/home/ec2-user/hotel-management-deploy-remote.sh"

Write-Host "`n[1/4] Building Spring Boot application..." -ForegroundColor Cyan
Push-Location $ProjectPath
try {
    & mvn clean package -DskipTests
    if ($LASTEXITCODE -ne 0) { Stop-Deployment "Maven build failed. Existing EC2 deployment was not changed." }
}
finally {
    Pop-Location
}

if (-not (Test-Path $LocalJar)) {
    Stop-Deployment "Expected JAR not found: $LocalJar. Check <finalName> in pom.xml."
}

$EnvContent = [System.IO.File]::ReadAllText($LocalEnvConfig)
foreach ($RequiredKey in @("DB_USERNAME", "DB_PASSWORD", "JPA_DDL_AUTO", "JWT_SECRET_KEY")) {
  if ($EnvContent -notmatch "(?m)^\s*${RequiredKey}=.+$") {
    Stop-Deployment "Required key ${RequiredKey} is missing from hotel-management.env."
  }
}
[System.IO.File]::WriteAllText($LocalEnvFile, $EnvContent, [System.Text.UTF8Encoding]::new($false))
$EnvContent = $null

Write-Host "`n[2/4] Uploading JAR to EC2..." -ForegroundColor Cyan
& scp -i $PemFile $LocalJar "${Ec2Host}:$RemoteUploadJar"
if ($LASTEXITCODE -ne 0) {
  Remove-Item $LocalEnvFile -ErrorAction SilentlyContinue
  Stop-Deployment "JAR upload failed. Existing EC2 deployment was not changed."
}
& scp -i $PemFile $LocalEnvFile "${Ec2Host}:$RemoteEnvUpload"
$EnvUploadExitCode = $LASTEXITCODE
Remove-Item $LocalEnvFile -ErrorAction SilentlyContinue
if ($EnvUploadExitCode -ne 0) { Stop-Deployment "Environment file upload failed. Existing EC2 deployment was not changed." }

# This remote script backs up the previous JAR, installs the new one,
# creates/updates the systemd service, restarts it, and rolls back on failure.
$ProfileLine = ""
if (-not [string]::IsNullOrWhiteSpace($SpringProfile)) {
    $SafeProfile = $SpringProfile.Replace('"', '')
    $ProfileLine = "Environment=`"SPRING_PROFILES_ACTIVE=$SafeProfile`""
}

$RemoteScript = @'
#!/bin/bash
set -euo pipefail

APP_DIR="__APP_DIR__"
JAR_NAME="__JAR_NAME__"
SERVICE="__SERVICE_NAME__"
JAVA="__JAVA_PATH__"
UPLOAD="/home/ec2-user/${JAR_NAME}.upload"
ENV_UPLOAD="/home/ec2-user/hotel-management.env.upload"
ENV_DIR="/etc/hotel-management"
ENV_FILE="${ENV_DIR}/hotel-management.env"
TARGET="${APP_DIR}/${JAR_NAME}"
$LocalEnvConfig = Join-Path $ProjectPath "hotel-management.env"
UNIT="/etc/systemd/system/${SERVICE}.service"
BACKUP="${TARGET}.bak.$(date +%Y%m%d%H%M%S)"
ENV_BACKUP="${ENV_FILE}.bak.$(date +%Y%m%d%H%M%S)"

if ! command -v "$JAVA" >/dev/null 2>&1; then
  echo "Java executable not found at $JAVA"
  exit 1
fi

sudo mkdir -p "$APP_DIR"
sudo chown ec2-user:ec2-user "$APP_DIR"

if [ ! -f "$UPLOAD" ]; then
  echo "Uploaded JAR not found: $UPLOAD"
  exit 1
fi
foreach ($RequiredKey in @("DB_USERNAME", "DB_PASSWORD", "JPA_DDL_AUTO", "JWT_SECRET_KEY")) {
  if ($EnvContent -notmatch "(?m)^\s*${RequiredKey}=.+$") {
    Stop-Deployment "Required key ${RequiredKey} is missing from hotel-management.env."
  }
}
[System.IO.File]::WriteAllText($LocalEnvFile, $EnvContent, [System.Text.UTF8Encoding]::new($false))

sudo mkdir -p "$ENV_DIR"
if sudo test -f "$ENV_FILE"; then
  sudo cp "$ENV_FILE" "$ENV_BACKUP"
  HAD_ENV=1
fi
sudo install -o root -g root -m 0600 "$ENV_UPLOAD" "${ENV_FILE}.new"
sudo mv "${ENV_FILE}.new" "$ENV_FILE"

sudo install -o ec2-user -g ec2-user -m 0644 "$UPLOAD" "${TARGET}.new"
sudo mv "${TARGET}.new" "$TARGET"

sudo tee "$UNIT" >/dev/null <<'UNIT_EOF'
[Unit]
Description=Hotel Management Spring Boot Application
Wants=network-online.target
After=network-online.target

[Service]
Type=simple
User=ec2-user
WorkingDirectory=/opt/hotel-management
EnvironmentFile=-/etc/hotel-management/hotel-management.env
__PROFILE_LINE__
ExecStart=/usr/bin/java -jar /opt/hotel-management/hotel-management-system.jar
SuccessExitStatus=143
Restart=on-failure
RestartSec=5

[Install]
WantedBy=multi-user.target
UNIT_EOF

sudo systemctl daemon-reload
sudo systemctl enable "$SERVICE"
if sudo systemctl restart "$SERVICE"; then
  # Verify both systemd and the application health endpoint (not just process state).
  for attempt in $(seq 1 60); do
    if sudo systemctl is-active --quiet "$SERVICE" \
      && curl --fail --silent --show-error --max-time 2 \
        "http://127.0.0.1:8081/hotel-management-api/actuator/health" >/dev/null; then
      echo "Deployment successful. Service and health endpoint are active."
      sudo systemctl --no-pager --full status "$SERVICE" || true
      rm -f "$UPLOAD" "$ENV_UPLOAD"
      exit 0
    fi
    sleep 2
  done
fi

if sudo systemctl is-active --quiet "$SERVICE"; then
  echo "Service is running but did not pass the health check. Rolling back..."
else
  echo "New deployment did not become active. Rolling back..."
fi
sudo journalctl -u "$SERVICE" -n 60 --no-pager || true

if [ "$HAD_OLD" -eq 1 ]; then
  sudo cp "$BACKUP" "$TARGET"
  if [ "$HAD_ENV" -eq 1 ]; then
    sudo cp "$ENV_BACKUP" "$ENV_FILE"
  else
    sudo rm -f "$ENV_FILE"
  fi
  sudo systemctl restart "$SERVICE" || true
  echo "Previous JAR restored from $BACKUP"
else
  if [ "$HAD_ENV" -eq 1 ]; then
    sudo cp "$ENV_BACKUP" "$ENV_FILE"
  else
    sudo rm -f "$ENV_FILE"
  fi
  sudo systemctl stop "$SERVICE" || true
  echo "No previous JAR existed; new deployment has been stopped."
fi

rm -f "$ENV_UPLOAD"
exit 1
'@

$RemoteScript = $RemoteScript.Replace("__APP_DIR__", $RemoteAppDir)
$RemoteScript = $RemoteScript.Replace("__JAR_NAME__", $JarName)
$RemoteScript = $RemoteScript.Replace("__SERVICE_NAME__", $ServiceName)
$RemoteScript = $RemoteScript.Replace("__JAVA_PATH__", $JavaPath)
if ([string]::IsNullOrWhiteSpace($ProfileLine)) {
    $RemoteScript = $RemoteScript.Replace("__PROFILE_LINE__", "")
} else {
    $RemoteScript = $RemoteScript.Replace("__PROFILE_LINE__", $ProfileLine)
}

# Write without a UTF-8 BOM so Bash can execute the script cleanly.
[System.IO.File]::WriteAllText($RemoteScriptLocal, $RemoteScript, [System.Text.UTF8Encoding]::new($false))

Write-Host "`n[3/4] Uploading deployment script..." -ForegroundColor Cyan
& scp -i $PemFile $RemoteScriptLocal "${Ec2Host}:$RemoteScriptPath"
if ($LASTEXITCODE -ne 0) { Stop-Deployment "Could not upload remote deployment script." }

Write-Host "`n[4/4] Installing and restarting the systemd service..." -ForegroundColor Cyan
& ssh -i $PemFile $Ec2Host "chmod 600 '$RemoteEnvUpload' && chmod 700 '$RemoteScriptPath' && bash '$RemoteScriptPath'"
$DeployExitCode = $LASTEXITCODE

Remove-Item $RemoteScriptLocal -ErrorAction SilentlyContinue

if ($DeployExitCode -ne 0) {
    Stop-Deployment "Remote deployment failed. Check the EC2 service logs: sudo journalctl -u $ServiceName -n 100 --no-pager"
}

Write-Host "`nDeployment completed successfully!" -ForegroundColor Green
Write-Host "Service: $ServiceName"
Write-Host "JAR: $RemoteJar"
Write-Host "Check logs with: ssh -i `"$PemFile`" $Ec2Host `"sudo journalctl -u $ServiceName -f`""

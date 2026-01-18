@echo off
setlocal enabledelayedexpansion

REM === Ask for profile ===
set /p PROFILE=Enter profile [dev/prod/etc]: 

REM === Set variables ===
set SERVICE_NAME=groceries-auth
set CONFIG_FILE=consul\config\application-consul-%PROFILE%.yml
set KV_PATH=config/%SERVICE_NAME%,%PROFILE%/application.yml

REM === Check if file exists ===
if not exist "%CONFIG_FILE%" (
    echo ❌ Config file not found: %CONFIG_FILE%
    exit /b 1
)

echo 📤 Uploading config file for profile '%PROFILE%' to Consul...

REM === Use curl to upload to Consul KV ===
curl -X PUT --data-binary "@%CONFIG_FILE%" http://localhost:8500/v1/kv/%KV_PATH%

if %errorlevel% neq 0 (
    echo ❌ Failed to upload to Consul.
    exit /b 1
)

echo ✅ Uploaded successfully to Consul KV path: %KV_PATH%
pause
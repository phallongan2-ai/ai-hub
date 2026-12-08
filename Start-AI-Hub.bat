@echo off
setlocal
chcp 65001 >nul
powershell.exe -NoLogo -NoProfile -File "%~dp0scripts\Manage-AIHub.ps1" -Action Start %*
set "aihub_exit=%errorlevel%"
if not "%aihub_exit%"=="0" if "%~1"=="" pause
exit /b %aihub_exit%

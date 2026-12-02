@echo off
setlocal EnableExtensions EnableDelayedExpansion
chcp 65001 >nul
cd /d "%~dp0"

set "APP_ID=com.weightloss.helper"
set "MAIN_ACTIVITY=com.weightloss.helper.MainActivity"
set "SDK_DIR="
set "ADB_PATH="
set "DEVICE_SERIAL="
set "APK_PATH="

call :resolve_sdk
if errorlevel 1 goto :sdk_missing

call :resolve_adb
if errorlevel 1 goto :adb_missing

set "ANDROID_HOME=%SDK_DIR%"
set "ANDROID_SDK_ROOT=%SDK_DIR%"

if not exist "%~dp0gradlew.bat" goto :wrapper_missing
if not exist "%~dp0gradle\wrapper\gradle-wrapper.jar" goto :wrapper_missing

echo.
echo [1/4] 正在编译 Debug APK...
call "%~dp0gradlew.bat" assembleDebug --console=plain
if errorlevel 1 goto :build_failed

if not exist "%~dp0build\outputs\apk\debug" goto :apk_missing
for /r "%~dp0build\outputs\apk\debug" %%F in (*.apk) do set "APK_PATH=%%~fF"
if not defined APK_PATH goto :apk_missing

echo.
echo [2/4] 正在查找已连接的 Android 设备...
"%ADB_PATH%" start-server >nul 2>&1
if errorlevel 1 goto :adb_failed

set /a AUTHORIZED_COUNT=0
for /f "skip=1 tokens=1,2" %%A in ('"%ADB_PATH%" devices 2^>nul') do (
    if /I "%%B"=="device" (
        set /a AUTHORIZED_COUNT+=1
        set "DEVICE_SERIAL=%%A"
        if !AUTHORIZED_COUNT! EQU 1 echo   已连接：%%A
        if !AUTHORIZED_COUNT! GTR 1 echo   已连接：%%A
    )
)

if !AUTHORIZED_COUNT! EQU 0 goto :no_device

if !AUTHORIZED_COUNT! GTR 1 (
    echo.
    echo 检测到多个设备，请输入要使用的设备序列号：
    set /p "DEVICE_SERIAL=序列号："
    set "DEVICE_FOUND=0"
    for /f "skip=1 tokens=1,2" %%A in ('"%ADB_PATH%" devices 2^>nul') do (
        if /I "%%B"=="device" if /I "%%A"=="!DEVICE_SERIAL!" set "DEVICE_FOUND=1"
    )
    if "!DEVICE_FOUND!"=="0" goto :invalid_device
)

echo.
echo [3/4] 正在安装到设备 !DEVICE_SERIAL!...
"%ADB_PATH%" -s "!DEVICE_SERIAL!" install -r -t "!APK_PATH!"
if errorlevel 1 goto :install_failed

echo.
echo [4/4] 正在启动减重助手...
"%ADB_PATH%" -s "!DEVICE_SERIAL!" shell am force-stop "%APP_ID%" >nul 2>&1
"%ADB_PATH%" -s "!DEVICE_SERIAL!" shell am start -W -n "%APP_ID%/%MAIN_ACTIVITY%"
if errorlevel 1 goto :launch_failed

echo.
echo 启动完成。
if /I not "%CI%"=="1" pause
exit /b 0

:resolve_sdk
if defined ANDROID_SDK_ROOT if exist "%ANDROID_SDK_ROOT%\platform-tools\adb.exe" (
    set "SDK_DIR=%ANDROID_SDK_ROOT%"
    exit /b 0
)
if defined ANDROID_HOME if exist "%ANDROID_HOME%\platform-tools\adb.exe" (
    set "SDK_DIR=%ANDROID_HOME%"
    exit /b 0
)
if exist "%LOCALAPPDATA%\Android\Sdk\platform-tools\adb.exe" (
    set "SDK_DIR=%LOCALAPPDATA%\Android\Sdk"
    exit /b 0
)
if exist "D:\Android\Sdk\platform-tools\adb.exe" (
    set "SDK_DIR=D:\Android\Sdk"
    exit /b 0
)
if exist "%USERPROFILE%\AppData\Local\Android\Sdk\platform-tools\adb.exe" (
    set "SDK_DIR=%USERPROFILE%\AppData\Local\Android\Sdk"
    exit /b 0
)
exit /b 1

:resolve_adb
if defined SDK_DIR if exist "%SDK_DIR%\platform-tools\adb.exe" (
    set "ADB_PATH=%SDK_DIR%\platform-tools\adb.exe"
    exit /b 0
)
for /f "delims=" %%A in ('where adb 2^>nul') do (
    if not defined ADB_PATH set "ADB_PATH=%%A"
)
if defined ADB_PATH exit /b 0
exit /b 1

:sdk_missing
echo.
echo [错误] 未找到 Android SDK 的 platform-tools\adb.exe。
echo 请安装 Android SDK Platform-Tools，或设置 ANDROID_SDK_ROOT。
goto :fail

:adb_missing
echo.
echo [错误] 未找到 adb。请安装 Android SDK Platform-Tools 并加入 PATH。
goto :fail

:wrapper_missing
echo.
echo [错误] Gradle Wrapper 文件不完整。
echo 请确认存在 gradlew.bat 和 gradle\wrapper\gradle-wrapper.jar。
goto :fail

:build_failed
echo.
echo [错误] Debug APK 编译失败，请查看上方的 Gradle 错误信息。
goto :fail

:apk_missing
echo.
echo [错误] 编译完成，但未找到 Debug APK。
goto :fail

:adb_failed
echo.
echo [错误] 无法启动 adb 服务。
goto :fail

:no_device
echo.
echo [错误] 没有检测到已授权的 Android 设备。
echo 请连接手机，开启开发者选项和 USB 调试，并在手机上允许调试授权。
"%ADB_PATH%" devices -l
goto :fail

:invalid_device
echo.
echo [错误] 输入的设备序列号无效或设备未授权。
goto :fail

:install_failed
echo.
echo [错误] APK 安装失败，请检查设备空间、系统兼容性和 USB 连接。
goto :fail

:launch_failed
echo.
echo [错误] 应用已安装，但主界面启动失败。
goto :fail

:fail
if /I not "%CI%"=="1" pause
exit /b 1

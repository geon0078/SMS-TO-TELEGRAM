@echo off
echo ===================================================
echo   SMS to Telegram APK Build Script for Windows
echo ===================================================
echo.

REM Check if ANDROID_HOME is set
if "%ANDROID_HOME%"=="" (
    echo ❌ ANDROID_HOME environment variable is not set.
    echo Please set ANDROID_HOME to your Android SDK path.
    echo Example: set ANDROID_HOME=C:\Users\%USERNAME%\AppData\Local\Android\Sdk
    pause
    exit /b 1
)

echo ✅ Android SDK Path: %ANDROID_HOME%
echo.

REM Check if Java is installed
java -version >nul 2>&1
if errorlevel 1 (
    echo ❌ Java is not installed or not in PATH.
    echo Please install Java 8 or higher.
    pause
    exit /b 1
)

echo ✅ Java is installed
echo.

echo 📦 Downloading dependencies...
gradlew.bat build --refresh-dependencies

if errorlevel 1 (
    echo ❌ Failed to download dependencies
    pause
    exit /b 1
)

echo.
echo 🔨 Building APK...
gradlew.bat assembleRelease

if errorlevel 1 (
    echo.
    echo ❌ APK build failed!
    echo Please check the error messages above.
    pause
    exit /b 1
)

echo.
echo 🎉 APK build successful!
echo.
echo 📁 APK Location:
echo    app\build\outputs\apk\release\app-release.apk
echo.
echo 📱 Install command:
echo    adb install app\build\outputs\apk\release\app-release.apk
echo.
pause
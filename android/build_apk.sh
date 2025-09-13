#!/bin/bash

echo "=== SMS to Telegram APK 빌드 스크립트 ==="
echo

# Android SDK 경로 확인
if [ -z "$ANDROID_HOME" ]; then
    echo "❌ ANDROID_HOME 환경변수가 설정되지 않았습니다."
    echo "Android SDK 경로를 설정해주세요."
    exit 1
fi

echo "✅ Android SDK 경로: $ANDROID_HOME"

# Gradle Wrapper 권한 설정
chmod +x gradlew

echo "📦 의존성 다운로드 중..."
./gradlew build --refresh-dependencies

echo "🔨 APK 빌드 시작..."
./gradlew assembleRelease

if [ $? -eq 0 ]; then
    echo
    echo "🎉 APK 빌드 성공!"
    echo
    echo "📁 빌드된 APK 위치:"
    echo "   app/build/outputs/apk/release/app-release.apk"
    echo
    echo "📱 설치 방법:"
    echo "   adb install app/build/outputs/apk/release/app-release.apk"
    echo
else
    echo
    echo "❌ APK 빌드 실패!"
    echo "오류를 확인하고 다시 시도해주세요."
    exit 1
fi
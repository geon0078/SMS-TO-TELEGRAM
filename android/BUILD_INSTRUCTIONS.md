# SMS to Telegram Android APK 빌드 가이드

## 🛠️ 사전 요구사항

### 1. Java Development Kit (JDK) 8 이상 설치
```bash
# 확인 방법
java -version
javac -version
```

### 2. Android SDK 설치 방법

**Option A: Android Studio 설치 (권장)**
1. [Android Studio 다운로드](https://developer.android.com/studio)
2. 설치 후 SDK Manager에서 다음 설치:
   - Android SDK Platform 34
   - Android SDK Build-Tools 34.0.0
   - Android SDK Command-line Tools

**Option B: Command Line Tools만 설치**
1. [Command Line Tools 다운로드](https://developer.android.com/studio#command-tools)
2. 압축 해제 후 환경변수 설정

### 3. 환경변수 설정

**Windows:**
```cmd
set ANDROID_HOME=C:\Users\[사용자명]\AppData\Local\Android\Sdk
set PATH=%PATH%;%ANDROID_HOME%\platform-tools;%ANDROID_HOME%\tools
```

**Linux/Mac:**
```bash
export ANDROID_HOME=~/Android/Sdk
export PATH=$PATH:$ANDROID_HOME/platform-tools:$ANDROID_HOME/tools
```

## 🚀 APK 빌드 방법

### 방법 1: 자동 빌드 스크립트 사용

**Windows:**
```cmd
cd android
build_apk.bat
```

**Linux/Mac:**
```bash
cd android
chmod +x build_apk.sh
./build_apk.sh
```

### 방법 2: 수동 빌드

**Windows:**
```cmd
cd android
gradlew.bat clean
gradlew.bat assembleRelease
```

**Linux/Mac:**
```bash
cd android
./gradlew clean
./gradlew assembleRelease
```

## 📁 빌드 결과

성공적으로 빌드되면 다음 위치에 APK 파일이 생성됩니다:

```
app/build/outputs/apk/release/app-release.apk
```

## 📱 APK 설치 방법

### 1. ADB를 통한 설치
```bash
adb install app/build/outputs/apk/release/app-release.apk
```

### 2. 직접 설치
1. APK 파일을 안드로이드 기기로 전송
2. 파일 관리자에서 APK 파일 클릭
3. "알 수 없는 소스" 허용 후 설치

## 🐛 문제 해결

### 빌드 오류 해결

**1. Java/Gradle 관련 오류**
```bash
# Gradle 캐시 정리
gradlew clean

# 의존성 다시 다운로드
gradlew build --refresh-dependencies
```

**2. Android SDK 관련 오류**
- ANDROID_HOME 환경변수 확인
- SDK 버전 확인 (API 21-34 필요)
- Build Tools 설치 확인

**3. 메모리 부족 오류**
```bash
# gradle.properties에 추가
org.gradle.jvmargs=-Xmx4096m -XX:MaxPermSize=512m
```

### 권한 오류 (Linux/Mac)
```bash
chmod +x gradlew
```

### 네트워크 오류
```bash
# 프록시 설정 (필요시)
gradlew -Dhttp.proxyHost=proxy.company.com -Dhttp.proxyPort=8080 assembleRelease
```

## 📋 프로젝트 구조 확인

빌드 전에 다음 구조가 올바른지 확인하세요:

```
android/
├── app/
│   ├── build.gradle
│   ├── proguard-rules.pro
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/sms/telegram/monitor/
│           │   ├── MainActivity.kt
│           │   ├── SmsReceiver.kt
│           │   └── SmsMonitorService.kt
│           └── res/
│               ├── drawable/
│               ├── layout/
│               │   └── activity_main.xml
│               ├── mipmap-*/
│               └── values/
│                   ├── colors.xml
│                   ├── strings.xml
│                   └── themes.xml
├── gradle/
│   └── wrapper/
│       ├── gradle-wrapper.jar
│       └── gradle-wrapper.properties
├── build.gradle
├── gradle.properties
├── gradlew
├── gradlew.bat
└── settings.gradle
```

## 🎯 빌드 성공 확인

빌드가 성공하면 다음과 같은 메시지가 표시됩니다:

```
BUILD SUCCESSFUL in 2m 34s
```

APK 파일이 생성되었는지 확인:
```bash
ls -la app/build/outputs/apk/release/
```

## 📱 앱 기능 테스트

APK 설치 후 다음 기능들을 테스트하세요:

1. ✅ 앱 실행
2. ✅ 텔레그램 봇 설정
3. ✅ 연결 테스트
4. ✅ SMS 권한 요청
5. ✅ 배터리 최적화 해제
6. ✅ 모니터링 시작
7. ✅ SMS 수신 및 텔레그램 전송 확인

## 🔒 서명된 APK 생성 (Play Store 배포용)

```bash
# 서명 키 생성
keytool -genkey -v -keystore release-key.keystore -alias release -keyalg RSA -keysize 2048 -validity 10000

# 서명된 APK 빌드
gradlew assembleRelease
```

## 📞 지원

문제가 발생하면 다음을 확인하세요:

1. Java, Android SDK 설치 상태
2. 환경변수 설정
3. 네트워크 연결
4. 프로젝트 파일 완성도

빌드 로그를 확인하여 구체적인 오류 메시지를 찾아보세요.
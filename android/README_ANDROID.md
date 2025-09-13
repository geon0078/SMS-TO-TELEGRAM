# SMS to Telegram - Android APK

사용자가 쉽게 변수를 설정할 수 있는 Android 앱입니다.

## 🎯 주요 기능

- **📱 직관적인 GUI**: 텔레그램 봇 토큰과 채팅방 ID를 쉽게 입력
- **🔐 자동 권한 관리**: SMS 권한 자동 요청 및 배터리 최적화 해제
- **⚡ 실시간 모니터링**: SMS 수신 시 즉시 텔레그램으로 전송
- **📊 상태 표시**: 모니터링 상태와 로그를 실시간으로 확인
- **🔄 백그라운드 실행**: 앱을 닫아도 계속 모니터링

## 🛠️ APK 빌드 방법

### 사전 요구사항
1. **Android Studio** 설치
2. **Android SDK** 설치 (API 21 이상)
3. **Java 8** 이상

### 빌드 단계

1. **프로젝트 열기**
   ```bash
   cd android
   ```

2. **자동 빌드 (추천)**
   ```bash
   bash build_apk.sh
   ```

3. **수동 빌드**
   ```bash
   ./gradlew assembleRelease
   ```

### 빌드 결과
- **APK 위치**: `app/build/outputs/apk/release/app-release.apk`
- **크기**: 약 5-10MB
- **최소 Android 버전**: Android 5.0 (API 21)

## 📱 앱 설치 및 사용법

### 1. APK 설치
```bash
adb install app/build/outputs/apk/release/app-release.apk
```

또는 APK 파일을 안드로이드 기기로 전송하여 직접 설치

### 2. 앱 설정
1. **텔레그램 봇 생성**
   - @BotFather에서 봇 생성
   - 받은 토큰을 앱에 입력

2. **채팅방 ID 확인**
   - @userinfobot에서 Chat ID 확인
   - 앱에 Chat ID 입력

3. **연결 테스트**
   - "연결 테스트" 버튼 클릭
   - 텔레그램으로 테스트 메시지 수신 확인

### 3. 모니터링 시작
1. **권한 허용**
   - "SMS 권한 요청" 버튼 클릭
   - "배터리 최적화 해제" 버튼 클릭

2. **모니터링 활성화**
   - "SMS 모니터링 활성화" 스위치 ON
   - 상태가 "활성화됨"으로 변경 확인

## 🎨 앱 화면 구성

### 메인 화면
- **📱 SMS to Telegram** - 앱 타이틀
- **🤖 텔레그램 봇 설정** - 봇 토큰과 채팅방 ID 입력
- **📊 모니터링 상태** - 현재 상태 표시 및 ON/OFF 스위치
- **🔐 권한 설정** - SMS 권한 및 배터리 최적화 설정
- **📋 최근 활동** - 실시간 로그 표시

### 주요 버튼
- **연결 테스트**: 텔레그램 연결 확인
- **SMS 권한 요청**: SMS 읽기 권한 요청
- **배터리 최적화 해제**: 백그라운드 실행 보장
- **로그 지우기**: 활동 로그 초기화

## 🔧 기술 스펙

- **언어**: Kotlin
- **최소 SDK**: API 21 (Android 5.0)
- **타겟 SDK**: API 34 (Android 14)
- **권한**: 
  - `RECEIVE_SMS`: SMS 수신 감지
  - `READ_SMS`: SMS 내용 읽기
  - `INTERNET`: 텔레그램 API 통신
  - `FOREGROUND_SERVICE`: 백그라운드 실행

## 📁 프로젝트 구조

```
android/
├── app/
│   ├── src/main/
│   │   ├── java/com/sms/telegram/monitor/
│   │   │   ├── MainActivity.kt          # 메인 액티비티
│   │   │   ├── SmsReceiver.kt          # SMS 수신 리시버
│   │   │   └── SmsMonitorService.kt    # 백그라운드 서비스
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   └── activity_main.xml   # 메인 화면 레이아웃
│   │   │   ├── values/
│   │   │   │   ├── colors.xml          # 컬러 정의
│   │   │   │   ├── strings.xml         # 문자열 리소스
│   │   │   │   └── themes.xml          # 테마 설정
│   │   │   └── drawable/               # 아이콘 및 배경
│   │   └── AndroidManifest.xml         # 앱 설정 및 권한
│   └── build.gradle                    # 앱 빌드 설정
├── build.gradle                        # 프로젝트 빌드 설정
├── settings.gradle                     # 프로젝트 설정
└── build_apk.sh                       # 자동 빌드 스크립트
```

## 🚀 배포 준비

### Play Store 배포용
1. **서명 키 생성**
   ```bash
   keytool -genkey -v -keystore release-key.keystore -alias release -keyalg RSA -keysize 2048 -validity 10000
   ```

2. **서명된 APK 빌드**
   ```bash
   ./gradlew assembleRelease
   ```

### 직접 배포용
- 현재 빌드된 APK는 디버그 서명으로 바로 설치 가능
- 사이드로딩(알 수 없는 소스) 설정 필요

## 📋 테스트 체크리스트

- [ ] 앱 설치 확인
- [ ] 텔레그램 봇 설정
- [ ] 연결 테스트 성공
- [ ] SMS 권한 허용
- [ ] 배터리 최적화 해제
- [ ] 모니터링 활성화
- [ ] SMS 수신 테스트
- [ ] 텔레그램 메시지 수신 확인
- [ ] 백그라운드 실행 확인

## 🔒 보안 고려사항

- 봇 토큰은 앱 내부 저장소에 암호화되어 저장
- SMS 내용은 로컬에 저장되지 않음
- 네트워크 통신은 HTTPS로 암호화
- 권한은 최소 필요 범위로 제한

## 🐛 문제 해결

### 빌드 오류
- Android SDK 경로 확인
- Gradle 캐시 삭제: `./gradlew clean`
- 의존성 재다운로드: `./gradlew build --refresh-dependencies`

### 설치 오류
- 알 수 없는 소스 허용 설정
- 기존 앱 삭제 후 재설치
- 저장 공간 확인

### 실행 오류
- 권한 설정 확인
- 네트워크 연결 확인
- 텔레그램 설정 재입력
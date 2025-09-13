# Android Studio에서 SMS to Telegram APK 배포 가이드

## 🚀 Android Studio로 프로젝트 열기

### 1. Android Studio 설치
- [Android Studio 공식 사이트](https://developer.android.com/studio)에서 최신 버전 다운로드
- 설치 시 Android SDK, Android SDK Platform, Android Virtual Device 모두 선택

### 2. 프로젝트 가져오기
1. **Android Studio 실행**
2. **"Open an Existing Project" 선택**
3. **`D:\SMS-TO-TELEGRAM\code\android` 폴더 선택**
4. **"OK" 클릭**

### 3. 초기 설정
```
🔄 Gradle 동기화 대기 (첫 실행 시 몇 분 소요)
📦 필요한 SDK 구성 요소 자동 다운로드
✅ "BUILD SUCCESSFUL" 메시지 확인
```

## 🔧 프로젝트 설정 확인

### 1. SDK 버전 확인
- **File → Project Structure → Project**
  - Compile SDK Version: 34
  - Build Tools Version: 34.0.0

### 2. 앱 모듈 설정 확인
- **File → Project Structure → Modules → app**
  - Compile SDK Version: 34
  - Build Tools Version: 34.0.0
  - Min SDK Version: 21
  - Target SDK Version: 34

## 🏗️ APK 빌드 방법

### 방법 1: 디버그 APK 빌드 (테스트용)

1. **Build → Build Bundle(s) / APK(s) → Build APK(s)**
2. **빌드 완료 후 "locate" 링크 클릭**
3. **위치:** `app/build/outputs/apk/debug/app-debug.apk`

### 방법 2: 릴리즈 APK 빌드 (배포용)

1. **Build → Generate Signed Bundle / APK**
2. **"APK" 선택 → Next**
3. **키스토어 생성 또는 선택**

#### 새 키스토어 생성:
```
✅ Create new... 클릭
📁 Key store path: D:\SMS-TO-TELEGRAM\release-key.jks
🔑 Password: [강력한 비밀번호 입력]
🔐 Key alias: release
🔑 Key password: [키 비밀번호 입력]
📋 Certificate 정보 입력:
   - First and Last Name: [개발자 이름]
   - Organization: [조직명]
   - Country: KR
```

4. **Next → Release 선택 → Finish**
5. **위치:** `app/build/outputs/apk/release/app-release.apk`

## 📱 테스트 방법

### 1. 에뮬레이터에서 테스트

1. **Tools → AVD Manager**
2. **"Create Virtual Device" 클릭**
3. **Phone → Pixel 7 선택 → Next**
4. **API 34 (Android 14) 선택 → Download → Next**
5. **"Run" 버튼 클릭하여 앱 실행**

### 2. 실제 기기에서 테스트

1. **USB 디버깅 활성화:**
   ```
   Settings → About phone → Build number (7번 탭)
   Settings → Developer options → USB debugging ON
   ```

2. **기기 연결 후 "Run" 버튼 클릭**

## 📦 배포 방법

### 방법 1: Google Play Store 배포

#### 1. Play Console 계정 준비
- [Play Console](https://play.google.com/console) 가입 ($25 등록비)
- 개발자 계정 인증 완료

#### 2. 앱 번들 생성
1. **Build → Generate Signed Bundle / APK**
2. **"Android App Bundle" 선택**
3. **키스토어로 서명**
4. **Release 빌드 선택**

#### 3. Play Console에 업로드
1. **새 앱 만들기**
2. **앱 세부정보 입력:**
   ```
   📱 앱 이름: SMS to Telegram
   📝 설명: SMS를 텔레그램으로 자동 전송하는 앱
   🏷️ 카테고리: 도구
   🔞 연령 등급: 전체
   ```

3. **App Bundle 업로드 (.aab 파일)**
4. **스토어 등록정보 작성**
5. **검토 요청**

### 방법 2: 직접 배포 (사이드로딩)

#### 1. APK 파일 공유
- **위치:** `app/build/outputs/apk/release/app-release.apk`
- **공유 방법:** 
  - 웹사이트 업로드
  - GitHub Releases
  - 이메일/메신저 전송

#### 2. 사용자 설치 방법
1. **APK 파일 다운로드**
2. **"알 수 없는 소스" 허용:**
   ```
   Settings → Security → Unknown sources ON
   또는
   Settings → Apps → Special access → Install unknown apps
   ```
3. **APK 파일 클릭하여 설치**

## 🔐 보안 및 최적화

### 1. ProGuard/R8 활성화 (코드 난독화)
```gradle
// app/build.gradle에 추가
android {
    buildTypes {
        release {
            minifyEnabled true
            proguardFiles getDefaultProguardFile('proguard-android-optimize.txt'), 'proguard-rules.pro'
        }
    }
}
```

### 2. 앱 서명 확인
```bash
# 서명 정보 확인
keytool -list -v -keystore release-key.jks
```

### 3. APK 크기 최적화
1. **Build → Analyze APK**
2. **APK 파일 선택하여 크기 분석**
3. **불필요한 리소스 제거**

## 📊 배포 후 모니터링

### 1. Play Console 모니터링 (Play Store 배포 시)
- **설치 통계**
- **충돌 보고서**
- **사용자 피드백**
- **평점 및 리뷰**

### 2. Firebase Analytics 연동 (선택사항)
```gradle
// app/build.gradle에 추가
implementation 'com.google.firebase:firebase-analytics'
```

## 🐛 문제 해결

### 빌드 오류
```bash
# Gradle 캐시 정리
./gradlew clean

# Android Studio 캐시 정리
File → Invalidate Caches and Restart
```

### 서명 오류
- 키스토어 경로 확인
- 비밀번호 정확성 확인
- 키스토어 파일 백업 보관

### 설치 오류
- 최소 SDK 버전 확인 (Android 5.0 이상)
- 저장 공간 확인
- 권한 설정 확인

## 📋 체크리스트

### 배포 전 확인사항
- [ ] 모든 기능 테스트 완료
- [ ] 권한 설정 확인
- [ ] 앱 아이콘 및 메타데이터 설정
- [ ] 키스토어 안전하게 보관
- [ ] 버전 코드/이름 업데이트
- [ ] ProGuard 설정 (릴리즈 빌드)

### Play Store 배포 시 추가 확인
- [ ] 스토어 등록정보 작성
- [ ] 스크린샷 준비 (최소 2개)
- [ ] 개인정보처리방침 URL
- [ ] 연령 등급 설정
- [ ] 콘텐츠 가이드라인 준수

## 🚀 자동화 배포 (고급)

### GitHub Actions 설정
```yaml
# .github/workflows/build.yml
name: Build APK
on: [push]
jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - name: Setup JDK
      uses: actions/setup-java@v1
      with:
        java-version: '11'
    - name: Build APK
      run: ./gradlew assembleRelease
    - name: Upload APK
      uses: actions/upload-artifact@v2
      with:
        name: app-release.apk
        path: app/build/outputs/apk/release/app-release.apk
```

이제 Android Studio에서 전문적으로 APK를 빌드하고 배포할 수 있습니다!
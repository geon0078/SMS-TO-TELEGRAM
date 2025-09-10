# SMS to Telegram Monitor

Termux와 Termux API를 사용하여 SMS를 자동으로 텔레그램으로 전송하는 시스템입니다.

## 사전 요구사항

1. **Termux 앱 설치**
   - Google Play Store에서 Termux 설치
   - F-Droid에서 최신 버전 설치 권장

2. **Termux:API 앱 설치**
   - Google Play Store 또는 F-Droid에서 설치
   - SMS 읽기 권한 필요

3. **필요한 패키지 설치**
   ```bash
   pkg update && pkg upgrade
   pkg install python termux-api
   pip install requests
   ```

## 설정 방법

### 1. 텔레그램 봇 생성

1. 텔레그램에서 @BotFather 검색
2. `/newbot` 명령어로 새 봇 생성
3. 봇 이름과 사용자명 설정
4. 받은 **봇 토큰**을 저장

### 2. 채팅방 ID 확인

**개인 채팅방:**
1. 텔레그램에서 @userinfobot 검색
2. 봇과 대화하여 Chat ID 확인

**그룹 채팅방:**
1. 그룹에 봇을 추가
2. 그룹에서 아무 메시지나 전송
3. 웹브라우저에서 다음 URL 접속:
   ```
   https://api.telegram.org/bot[봇토큰]/getUpdates
   ```
4. chat.id 값을 확인

### 3. 프로젝트 설정

1. **설정 파일 생성:**
   ```bash
   python telegram_config.py
   ```
   - 봇 토큰과 채팅방 ID 입력

2. **권한 설정:**
   ```bash
   chmod +x run_sms_monitor.sh
   ```

## 사용 방법

### 기본 실행
```bash
bash run_sms_monitor.sh
```

### 백그라운드 실행
```bash
nohup bash run_sms_monitor.sh > sms_monitor.log 2>&1 &
```

### 부팅 시 자동 실행 (선택사항)
```bash
# .bashrc 또는 .profile에 추가
echo "cd /data/data/com.termux/files/home/SMS-TO-TELEGRAM && nohup bash run_sms_monitor.sh > sms_monitor.log 2>&1 &" >> ~/.bashrc
```

## 중요한 권한 설정

1. **Termux:API 권한 허용**
   - Android 설정 > 앱 > Termux:API > 권한
   - SMS 권한 허용

2. **Termux 배터리 최적화 해제**
   - Android 설정 > 배터리 > 배터리 최적화
   - Termux와 Termux:API를 최적화하지 않음으로 설정

## 파일 구조

- `sms_monitor.py` - 메인 SMS 모니터링 스크립트
- `telegram_config.py` - 텔레그램 설정 도우미
- `run_sms_monitor.sh` - 실행 스크립트
- `telegram_config.sh` - 환경변수 설정 (자동 생성)

## 문제 해결

### SMS 권한 오류
```bash
termux-sms-list
```
이 명령어로 SMS 권한이 제대로 설정되었는지 확인

### 텔레그램 연결 오류
- 봇 토큰과 채팅방 ID 재확인
- 네트워크 연결 상태 확인
- 봇이 채팅방에 추가되어 있는지 확인

### 모니터링 중단
- Termux 앱이 백그라운드에서 종료되지 않도록 설정
- 배터리 최적화 해제 확인
- `nohup`을 사용한 백그라운드 실행 권장

## 기능

- 📱 실시간 SMS 수신 감지
- 📧 텔레그램으로 즉시 전송
- 🔒 발신자 번호와 시간 정보 포함
- 📝 깔끔한 메시지 포맷팅
- 🔄 자동 재연결 및 에러 처리

## 보안 주의사항

- 봇 토큰을 외부에 노출하지 마세요
- 개인정보가 포함된 SMS가 텔레그램으로 전송됩니다
- 신뢰할 수 있는 채팅방에서만 사용하세요
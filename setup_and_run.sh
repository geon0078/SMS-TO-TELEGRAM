#!/data/data/com.termux/files/usr/bin/bash

echo "=================================================="
echo "  SMS to Telegram Monitor - 완전 자동 설치 및 실행"
echo "=================================================="
echo

# 색상 정의
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# 로그 함수
log_info() {
    echo -e "${BLUE}[INFO]${NC} $1"
}

log_success() {
    echo -e "${GREEN}[SUCCESS]${NC} $1"
}

log_warning() {
    echo -e "${YELLOW}[WARNING]${NC} $1"
}

log_error() {
    echo -e "${RED}[ERROR]${NC} $1"
}

# 에러 처리
set -e
trap 'log_error "스크립트 실행 중 오류가 발생했습니다. 라인 $LINENO에서 중단됨"' ERR

echo "🚀 자동 설치를 시작합니다..."
echo

# 1. 패키지 업데이트 및 설치
log_info "패키지 저장소를 업데이트합니다..."
pkg update -y

log_info "필요한 패키지들을 설치합니다..."
pkg install -y python termux-api curl

log_info "Python 패키지를 설치합니다..."
pip install requests

log_success "모든 패키지 설치 완료!"
echo

# 2. 권한 확인
log_info "Termux API 권한을 확인합니다..."
if ! command -v termux-sms-list &> /dev/null; then
    log_error "termux-sms-list 명령어를 찾을 수 없습니다."
    log_error "Termux:API 앱이 설치되어 있는지 확인하세요."
    exit 1
fi

# SMS 권한 테스트
log_info "SMS 읽기 권한을 테스트합니다..."
if ! termux-sms-list > /dev/null 2>&1; then
    log_warning "SMS 읽기 권한이 허용되지 않았습니다."
    log_warning "Android 설정에서 Termux:API 앱에 SMS 권한을 허용해주세요."
    echo
    echo "권한 설정 방법:"
    echo "1. Android 설정 > 앱 > Termux:API > 권한"
    echo "2. SMS 권한을 '허용'으로 설정"
    echo "3. 이 스크립트를 다시 실행하세요"
    echo
    read -p "권한을 설정했으면 Enter를 누르세요..."
    
    # 권한 재확인
    if ! termux-sms-list > /dev/null 2>&1; then
        log_error "여전히 SMS 권한이 없습니다. 권한 설정 후 다시 실행하세요."
        exit 1
    fi
fi

log_success "SMS 권한 확인 완료!"
echo

# 3. 텔레그램 봇 설정
log_info "텔레그램 봇 설정을 시작합니다..."

if [ -f "telegram_config.sh" ]; then
    log_warning "기존 텔레그램 설정이 발견되었습니다."
    echo
    read -p "기존 설정을 사용하시겠습니까? (y/n): " use_existing
    if [[ $use_existing =~ ^[Yy]$ ]]; then
        log_info "기존 설정을 사용합니다."
    else
        rm -f telegram_config.sh
        log_info "기존 설정을 삭제하고 새로 설정합니다."
    fi
fi

if [ ! -f "telegram_config.sh" ]; then
    echo
    echo "=== 텔레그램 봇 생성 가이드 ==="
    echo
    echo "1. 텔레그램 앱을 열고 @BotFather를 검색하세요"
    echo "2. /newbot 명령어를 보내세요"
    echo "3. 봇 이름을 입력하세요 (예: SMS Monitor)"
    echo "4. 봇 사용자명을 입력하세요 (예: mysms_monitor_bot)"
    echo "5. 받은 토큰을 복사하세요"
    echo
    read -p "봇 토큰을 입력하세요: " bot_token
    
    if [ -z "$bot_token" ]; then
        log_error "봇 토큰이 입력되지 않았습니다."
        exit 1
    fi
    
    echo
    echo "=== 채팅방 ID 확인 가이드 ==="
    echo
    echo "개인 채팅방의 경우:"
    echo "1. 텔레그램에서 @userinfobot을 검색하세요"
    echo "2. /start를 보내면 당신의 Chat ID가 표시됩니다"
    echo
    echo "그룹 채팅방의 경우:"
    echo "1. 그룹에 봇을 추가하세요"
    echo "2. 그룹에서 아무 메시지나 보내세요"
    echo "3. 웹브라우저에서 다음 URL에 접속하세요:"
    echo "   https://api.telegram.org/bot${bot_token}/getUpdates"
    echo "4. 결과에서 chat.id 값을 찾으세요 (음수일 수 있음)"
    echo
    read -p "채팅방 ID를 입력하세요: " chat_id
    
    if [ -z "$chat_id" ]; then
        log_error "채팅방 ID가 입력되지 않았습니다."
        exit 1
    fi
    
    # 설정 파일 생성
    cat > telegram_config.sh << EOF
export TELEGRAM_BOT_TOKEN="${bot_token}"
export TELEGRAM_CHAT_ID="${chat_id}"
EOF
    
    log_success "텔레그램 설정이 저장되었습니다!"
fi

# 4. 텔레그램 연결 테스트
log_info "텔레그램 연결을 테스트합니다..."
source telegram_config.sh

test_response=$(curl -s "https://api.telegram.org/bot${TELEGRAM_BOT_TOKEN}/sendMessage" \
    -d chat_id="${TELEGRAM_CHAT_ID}" \
    -d text="🎉 SMS Monitor 설정이 완료되었습니다! 이제 SMS를 받을 때마다 이 채팅방으로 알림이 전송됩니다.")

if echo "$test_response" | grep -q '"ok":true'; then
    log_success "텔레그램 연결 테스트 성공!"
else
    log_error "텔레그램 연결 테스트 실패!"
    log_error "응답: $test_response"
    echo
    echo "가능한 원인:"
    echo "1. 봇 토큰이 잘못되었습니다"
    echo "2. 채팅방 ID가 잘못되었습니다"
    echo "3. 개인 채팅의 경우 봇과 한 번 대화를 시작해야 합니다"
    echo "4. 그룹 채팅의 경우 봇이 그룹에 추가되어야 합니다"
    exit 1
fi

echo

# 5. 배터리 최적화 안내
log_warning "중요: 배터리 최적화 설정 안내"
echo
echo "SMS 모니터링이 중단되지 않도록 다음 설정을 해주세요:"
echo
echo "1. Android 설정 > 배터리 > 배터리 최적화"
echo "2. 'Termux'와 'Termux:API'를 찾아서 '최적화하지 않음'으로 설정"
echo "3. Android 설정 > 앱 > Termux > 배터리 > 백그라운드 활동 허용"
echo
read -p "배터리 최적화 설정을 완료했으면 Enter를 누르세요..."

echo

# 6. 파일 권한 설정
log_info "실행 권한을 설정합니다..."
chmod +x sms_monitor.py
chmod +x run_sms_monitor.sh
chmod +x telegram_config.py

log_success "모든 설정이 완료되었습니다!"
echo

# 7. 실행 옵션 선택
echo "=== 실행 옵션을 선택하세요 ==="
echo
echo "1. 포그라운드에서 실행 (로그 확인 가능, Ctrl+C로 종료)"
echo "2. 백그라운드에서 실행 (터미널을 닫아도 계속 실행)"
echo "3. 설정만 완료하고 나중에 수동 실행"
echo
read -p "선택하세요 (1-3): " choice

case $choice in
    1)
        log_info "포그라운드에서 SMS 모니터링을 시작합니다..."
        echo "종료하려면 Ctrl+C를 누르세요."
        echo
        python3 sms_monitor.py
        ;;
    2)
        log_info "백그라운드에서 SMS 모니터링을 시작합니다..."
        nohup python3 sms_monitor.py > sms_monitor.log 2>&1 &
        PID=$!
        echo "PID: $PID"
        log_success "백그라운드에서 실행 중입니다!"
        echo
        echo "실행 상태 확인: ps aux | grep sms_monitor"
        echo "로그 확인: tail -f sms_monitor.log"
        echo "종료: kill $PID"
        ;;
    3)
        log_info "설정이 완료되었습니다."
        echo
        echo "수동 실행 방법:"
        echo "포그라운드: bash run_sms_monitor.sh"
        echo "백그라운드: nohup bash run_sms_monitor.sh > sms_monitor.log 2>&1 &"
        ;;
    *)
        log_warning "잘못된 선택입니다. 설정만 완료합니다."
        ;;
esac

echo
log_success "🎉 SMS to Telegram Monitor 설정 및 실행이 완료되었습니다!"
echo
echo "📱 이제 SMS를 받을 때마다 텔레그램으로 알림이 전송됩니다."
echo "❓ 문제가 발생하면 README.md 파일을 참고하세요."
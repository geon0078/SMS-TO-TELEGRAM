#!/data/data/com.termux/files/usr/bin/bash

echo "=== SMS to Telegram Monitor ==="
echo

if [ ! -f "telegram_config.sh" ]; then
    echo "❌ telegram_config.sh 파일이 없습니다."
    echo "먼저 python telegram_config.py 를 실행하여 설정을 완료하세요."
    exit 1
fi

echo "📱 Termux API 권한을 확인합니다..."
termux-sms-list > /dev/null 2>&1
if [ $? -ne 0 ]; then
    echo "❌ SMS 읽기 권한이 없습니다."
    echo "Termux 앱에서 SMS 권한을 허용해주세요."
    exit 1
fi

echo "✅ SMS 권한 확인됨"

echo "📧 텔레그램 설정을 로드합니다..."
source telegram_config.sh

if [ -z "$TELEGRAM_BOT_TOKEN" ] || [ -z "$TELEGRAM_CHAT_ID" ]; then
    echo "❌ 텔레그램 설정이 완전하지 않습니다."
    echo "python telegram_config.py 를 다시 실행하여 설정을 완료하세요."
    exit 1
fi

echo "✅ 텔레그램 설정 확인됨"
echo

echo "🚀 SMS 모니터링을 시작합니다..."
echo "종료하려면 Ctrl+C를 누르세요."
echo

python3 sms_monitor.py
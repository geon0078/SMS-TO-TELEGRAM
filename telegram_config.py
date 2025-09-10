#!/data/data/com.termux/files/usr/bin/python3

import os

def setup_telegram_config():
    print("=== Telegram Bot 설정 ===")
    print()
    
    print("1. BotFather를 통해 텔레그램 봇을 생성하세요:")
    print("   - 텔레그램에서 @BotFather 검색")
    print("   - /newbot 명령어로 새 봇 생성")
    print("   - 봇 토큰을 받으세요")
    print()
    
    bot_token = input("봇 토큰을 입력하세요: ").strip()
    
    print()
    print("2. 채팅방 ID를 얻으세요:")
    print("   - 텔레그램에서 @userinfobot 검색")
    print("   - 봇과 대화하여 Chat ID 확인")
    print("   - 또는 그룹방에 봇을 추가하고 그룹 ID 사용")
    print()
    
    chat_id = input("채팅방 ID를 입력하세요: ").strip()
    
    config_content = f"""export TELEGRAM_BOT_TOKEN="{bot_token}"
export TELEGRAM_CHAT_ID="{chat_id}"
"""
    
    with open('telegram_config.sh', 'w') as f:
        f.write(config_content)
    
    print()
    print("✅ 설정이 완료되었습니다!")
    print("telegram_config.sh 파일이 생성되었습니다.")
    print()
    print("다음 명령어로 환경변수를 로드하세요:")
    print("source telegram_config.sh")

if __name__ == "__main__":
    setup_telegram_config()
#!/data/data/com.termux/files/usr/bin/python3

import subprocess
import json
import time
import requests
import logging
from datetime import datetime
import os

logging.basicConfig(level=logging.INFO, format='%(asctime)s - %(levelname)s - %(message)s')
logger = logging.getLogger(__name__)

class SMSMonitor:
    def __init__(self, telegram_bot_token, telegram_chat_id):
        self.telegram_bot_token = telegram_bot_token
        self.telegram_chat_id = telegram_chat_id
        self.last_sms_count = 0
        
    def get_sms_messages(self):
        try:
            result = subprocess.run(['termux-sms-list'], capture_output=True, text=True)
            if result.returncode == 0:
                return json.loads(result.stdout)
            else:
                logger.error(f"Error getting SMS: {result.stderr}")
                return []
        except Exception as e:
            logger.error(f"Exception getting SMS: {e}")
            return []
    
    def send_to_telegram(self, message):
        url = f"https://api.telegram.org/bot{self.telegram_bot_token}/sendMessage"
        data = {
            'chat_id': self.telegram_chat_id,
            'text': message,
            'parse_mode': 'HTML'
        }
        
        try:
            response = requests.post(url, data=data)
            if response.status_code == 200:
                logger.info("Message sent to Telegram successfully")
                return True
            else:
                logger.error(f"Failed to send to Telegram: {response.text}")
                return False
        except Exception as e:
            logger.error(f"Exception sending to Telegram: {e}")
            return False
    
    def format_sms_message(self, sms):
        sender = sms.get('number', 'Unknown')
        body = sms.get('body', '')
        date = sms.get('received', '')
        
        if date:
            try:
                timestamp = int(date)
                formatted_date = datetime.fromtimestamp(timestamp/1000).strftime('%Y-%m-%d %H:%M:%S')
            except:
                formatted_date = date
        else:
            formatted_date = 'Unknown time'
        
        message = f"""📱 <b>새 SMS 수신</b>
        
발신자: <code>{sender}</code>
시간: <code>{formatted_date}</code>

메시지:
<pre>{body}</pre>"""
        
        return message
    
    def monitor_sms(self):
        logger.info("SMS monitoring started...")
        
        while True:
            try:
                sms_messages = self.get_sms_messages()
                current_count = len(sms_messages)
                
                if current_count > self.last_sms_count:
                    new_messages = sms_messages[:current_count - self.last_sms_count]
                    
                    for sms in new_messages:
                        formatted_message = self.format_sms_message(sms)
                        self.send_to_telegram(formatted_message)
                    
                    self.last_sms_count = current_count
                
                time.sleep(5)
                
            except KeyboardInterrupt:
                logger.info("SMS monitoring stopped by user")
                break
            except Exception as e:
                logger.error(f"Error in monitoring loop: {e}")
                time.sleep(10)

if __name__ == "__main__":
    bot_token = os.getenv('TELEGRAM_BOT_TOKEN')
    chat_id = os.getenv('TELEGRAM_CHAT_ID')
    
    if not bot_token or not chat_id:
        print("Error: TELEGRAM_BOT_TOKEN and TELEGRAM_CHAT_ID environment variables must be set")
        exit(1)
    
    monitor = SMSMonitor(bot_token, chat_id)
    monitor.monitor_sms()
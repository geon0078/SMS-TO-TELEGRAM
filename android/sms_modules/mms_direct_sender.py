#!/usr/bin/env python3
"""
Direct MMS Sender using multiple approaches
"""

import subprocess
import time
import json

class DirectMMSSender:
    def __init__(self):
        self.device_id = self._get_device_id()

    def _get_device_id(self):
        try:
            result = subprocess.run(['adb', 'devices'], capture_output=True, text=True)
            lines = result.stdout.strip().split('\n')[1:]
            for line in lines:
                if 'device' in line:
                    return line.split('\t')[0]
            return None
        except Exception:
            return None

    def send_mms_via_messaging_intent(self, phone_number, content, subject="Large Text File"):
        """Send MMS using messaging app intent"""
        try:
            # Create intent to compose MMS
            intent_cmd = [
                'adb', 'shell', 'am', 'start',
                '-a', 'android.intent.action.SENDTO',
                '-d', f'mmsto:{phone_number}',
                '--es', 'subject', subject,
                '--es', 'sms_body', content[:1000] + "..." if len(content) > 1000 else content,
                'com.google.android.apps.messaging'
            ]

            result = subprocess.run(intent_cmd, capture_output=True, text=True)
            print(f"MMS intent result: {result.returncode}")
            print(f"Output: {result.stdout}")

            if result.stderr:
                print(f"Error: {result.stderr}")

            return result.returncode == 0

        except Exception as e:
            print(f"Error sending MMS via intent: {e}")
            return False

    def send_mms_notification(self, phone_number, content):
        """Send MMS notification to trigger UI"""
        try:
            # Send notification that MMS is received
            notification_cmd = [
                'adb', 'shell', 'am', 'broadcast',
                '-a', 'android.intent.action.DATA_SMS_RECEIVED',
                '--es', 'pdus', '[]',
                '--es', 'sender', phone_number,
                '--es', 'content_type', 'text/plain',
                '--es', 'message_body', content[:500]
            ]

            result = subprocess.run(notification_cmd, capture_output=True, text=True)
            print(f"MMS notification sent: {result.returncode == 0}")
            return result.returncode == 0

        except Exception as e:
            print(f"Error sending MMS notification: {e}")
            return False

    def trigger_mms_download(self, phone_number, content):
        """Trigger MMS download simulation"""
        try:
            # Simulate MMS download trigger
            download_cmd = [
                'adb', 'shell', 'am', 'broadcast',
                '-a', 'android.provider.Telephony.WAP_PUSH_RECEIVED',
                '--es', 'data', content[:1000],
                '--es', 'sender', phone_number,
                '--ei', 'contentType', str(1),  # MMS content type
            ]

            result = subprocess.run(download_cmd, capture_output=True, text=True)
            print(f"MMS download trigger sent: {result.returncode == 0}")
            return result.returncode == 0

        except Exception as e:
            print(f"Error triggering MMS download: {e}")
            return False

    def send_comprehensive_mms_test(self, phone_number, file_path):
        """Send comprehensive MMS test using all methods"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            print(f"=== Comprehensive MMS Test ===")
            print(f"File: {file_path}")
            print(f"Size: {len(content)} characters")
            print(f"Target: {phone_number}")

            success_methods = []

            # Method 1: Direct messaging intent
            print(f"\n1. Trying messaging intent...")
            if self.send_mms_via_messaging_intent(phone_number, content):
                success_methods.append("Messaging Intent")

            time.sleep(2)

            # Method 2: MMS notification
            print(f"\n2. Trying MMS notification...")
            if self.send_mms_notification(phone_number, content):
                success_methods.append("MMS Notification")

            time.sleep(2)

            # Method 3: MMS download trigger
            print(f"\n3. Trying MMS download trigger...")
            if self.trigger_mms_download(phone_number, content):
                success_methods.append("MMS Download Trigger")

            print(f"\n=== Results ===")
            print(f"Successful methods: {len(success_methods)}")
            for method in success_methods:
                print(f"✓ {method}")

            return len(success_methods) > 0

        except Exception as e:
            print(f"Error in comprehensive test: {e}")
            return False

def main():
    sender = DirectMMSSender()

    if not sender.device_id:
        print("No Android device connected")
        return

    file_path = "sms_modules/MMS_test.txt"
    test_number = "01012345678"

    sender.send_comprehensive_mms_test(test_number, file_path)

if __name__ == "__main__":
    main()
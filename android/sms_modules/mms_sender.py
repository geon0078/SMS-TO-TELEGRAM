#!/usr/bin/env python3
"""
MMS Sender for Android Virtual Device
Sends text content as MMS messages
"""

import subprocess
import time
import json
import base64
import tempfile
import os
from datetime import datetime

class MMSSender:
    def __init__(self):
        self.device_id = self._get_device_id()

    def _get_device_id(self):
        """Get connected Android device ID"""
        try:
            result = subprocess.run(['adb', 'devices'], capture_output=True, text=True)
            lines = result.stdout.strip().split('\n')[1:]
            for line in lines:
                if 'device' in line:
                    return line.split('\t')[0]
            return None
        except Exception:
            return None

    def _create_text_as_attachment(self, text_content, filename="content.txt"):
        """Create a temporary text file to send as MMS attachment"""
        try:
            # Create temporary file
            temp_dir = tempfile.gettempdir()
            file_path = os.path.join(temp_dir, filename)

            with open(file_path, 'w', encoding='utf-8') as f:
                f.write(text_content)

            return file_path
        except Exception as e:
            print(f"Error creating attachment: {e}")
            return None

    def send_mms_via_intent(self, phone_number, text_content, subject="Large Text Content"):
        """Send MMS using Android intent with text content as attachment"""
        if not self.device_id:
            print("No Android device connected")
            return False

        try:
            # Create temporary file with content
            temp_file = self._create_text_as_attachment(text_content)
            if not temp_file:
                return False

            # Push file to device
            device_path = "/sdcard/temp_mms_content.txt"
            push_cmd = ['adb', 'push', temp_file, device_path]
            push_result = subprocess.run(push_cmd, capture_output=True, text=True)

            if push_result.returncode != 0:
                print(f"Failed to push file to device: {push_result.stderr}")
                return False

            # Send MMS intent with attachment
            intent_cmd = [
                'adb', 'shell', 'am', 'start',
                '-a', 'android.intent.action.SEND',
                '-t', 'text/plain',
                '--es', 'address', phone_number,
                '--es', 'subject', subject,
                '--es', 'sms_body', f"MMS Content ({len(text_content)} characters)",
                '--eu', 'android.intent.extra.STREAM', f"file://{device_path}",
                'com.google.android.apps.messaging'
            ]

            result = subprocess.run(intent_cmd, capture_output=True, text=True)

            # Clean up
            os.remove(temp_file)
            subprocess.run(['adb', 'shell', 'rm', device_path], capture_output=True)

            if result.returncode == 0:
                print(f"MMS intent sent successfully to {phone_number}")
                return True
            else:
                print(f"MMS intent failed: {result.stderr}")
                return False

        except Exception as e:
            print(f"Error sending MMS via intent: {e}")
            return False

    def send_mms_via_database(self, phone_number, text_content, subject="Large Content"):
        """Send MMS by inserting directly into Android MMS database"""
        if not self.device_id:
            print("No Android device connected")
            return False

        try:
            timestamp = int(time.time() * 1000)
            content_preview = text_content[:100] + "..." if len(text_content) > 100 else text_content

            # Insert MMS into database
            mms_insert_cmd = f'''
            adb shell "sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db \\
            'INSERT INTO pdu (thread_id, date, date_sent, msg_box, read, m_id, sub, m_type, m_size, ct_t) \\
            VALUES (1, {timestamp}, {timestamp}, 1, 0, \"mms_{timestamp}\", \"{subject}\", 128, {len(text_content)}, \"application/vnd.wap.multipart.related\");'"
            '''

            # Insert sender address
            addr_insert_cmd = f'''
            adb shell "sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db \\
            'INSERT INTO addr (msg_id, address, type) \\
            SELECT last_insert_rowid(), \"{phone_number}\", 137;'"
            '''

            # Insert content part
            part_insert_cmd = f'''
            adb shell "sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db \\
            'INSERT INTO part (mid, ct, text) \\
            SELECT last_insert_rowid(), \"text/plain\", \"{text_content.replace('\"', '\\\"')}\";'"
            '''

            print(f"Inserting MMS to {phone_number} with {len(text_content)} characters...")

            # Execute database insertions
            result1 = subprocess.run(mms_insert_cmd, shell=True, capture_output=True, text=True)
            result2 = subprocess.run(addr_insert_cmd, shell=True, capture_output=True, text=True)
            result3 = subprocess.run(part_insert_cmd, shell=True, capture_output=True, text=True)

            if all(r.returncode == 0 for r in [result1, result2, result3]):
                print("MMS inserted into database successfully")
                return True
            else:
                print("MMS database insertion failed")
                for i, result in enumerate([result1, result2, result3], 1):
                    if result.returncode != 0:
                        print(f"Step {i} failed: {result.stderr}")
                return False

        except Exception as e:
            print(f"Error inserting MMS into database: {e}")
            return False

    def send_mms_via_broadcast(self, phone_number, text_content, subject="MMS Content"):
        """Send MMS using broadcast intent"""
        try:
            timestamp = int(time.time() * 1000)

            broadcast_cmd = [
                'adb', 'shell', 'am', 'broadcast',
                '-a', 'android.provider.Telephony.MMS_RECEIVED',
                '--es', 'sender', phone_number,
                '--es', 'subject', subject,
                '--es', 'content', text_content[:1000],  # Limit content size
                '--el', 'timestamp', str(timestamp),
                '--ei', 'content_length', str(len(text_content))
            ]

            result = subprocess.run(broadcast_cmd, capture_output=True, text=True)

            if result.returncode == 0:
                print(f"MMS broadcast sent successfully from {phone_number}")
                print(f"Content size: {len(text_content)} characters")
                return True
            else:
                print(f"MMS broadcast failed: {result.stderr}")
                return False

        except Exception as e:
            print(f"Error sending MMS broadcast: {e}")
            return False

    def send_text_file_as_mms(self, phone_number, file_path):
        """Send entire text file as MMS"""
        try:
            with open(file_path, 'r', encoding='utf-8') as f:
                content = f.read()

            filename = os.path.basename(file_path)
            subject = f"File: {filename} ({len(content)} chars)"

            print(f"Sending {file_path} as MMS to {phone_number}")
            print(f"File size: {len(content)} characters")

            # Try multiple methods
            methods = [
                ("Database insertion", self.send_mms_via_database),
                ("Broadcast intent", self.send_mms_via_broadcast),
                ("Intent with attachment", self.send_mms_via_intent)
            ]

            for method_name, method_func in methods:
                print(f"\nTrying {method_name}...")
                if method_func(phone_number, content, subject):
                    print(f"Success with {method_name}")
                    return True
                else:
                    print(f"Failed with {method_name}")

            print("All MMS sending methods failed")
            return False

        except FileNotFoundError:
            print(f"File not found: {file_path}")
            return False
        except Exception as e:
            print(f"Error reading file: {e}")
            return False

def main():
    sender = MMSSender()

    if not sender.device_id:
        print("Error: No Android device connected")
        return

    # Test with MMS_test.txt
    file_path = "sms_modules/MMS_test.txt"
    test_number = "01012345678"

    print("=== MMS File Sender ===")
    print(f"Device: {sender.device_id}")
    print(f"Target: {test_number}")

    if os.path.exists(file_path):
        sender.send_text_file_as_mms(test_number, file_path)
    else:
        print(f"Test file not found: {file_path}")

if __name__ == "__main__":
    main()
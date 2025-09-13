#!/usr/bin/env python3
"""
Simple MMS Injection Test
"""

import subprocess
import time

def inject_mms_simple():
    """Simple MMS injection into database"""

    # Read the content
    with open('sms_modules/MMS_test.txt', 'r', encoding='utf-8') as f:
        content = f.read().replace('\n', ' ').replace('\r', '')

    # Clean content for database insertion
    clean_content = content.replace('"', '\\"').replace("'", "\\'")
    if len(clean_content) > 1000:
        clean_content = clean_content[:1000] + "..."

    phone_number = "01012345678"
    timestamp = int(time.time() * 1000)

    print(f"Injecting MMS from {phone_number}")
    print(f"Content length: {len(clean_content)} characters")
    print(f"Timestamp: {timestamp}")

    try:
        # Simple MMS database insertion
        cmd = f'''adb shell "echo 'INSERT INTO pdu (thread_id, date, msg_box, read, m_id, sub, m_type, m_size) VALUES (1, {timestamp}, 1, 0, \\"mms_{timestamp}\\", \\"Large Text File\\", 128, {len(clean_content)});' | sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db"'''

        print("Executing database command...")
        result = subprocess.run(cmd, shell=True, capture_output=True, text=True)

        if result.returncode == 0:
            print("✓ MMS record inserted successfully")

            # Insert address
            addr_cmd = f'''adb shell "echo 'INSERT INTO addr (msg_id, address, type) SELECT last_insert_rowid(), \\"{phone_number}\\", 137;' | sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db"'''

            addr_result = subprocess.run(addr_cmd, shell=True, capture_output=True, text=True)

            if addr_result.returncode == 0:
                print("✓ Address inserted successfully")

                # Insert content part
                part_cmd = f'''adb shell "echo 'INSERT INTO part (mid, ct, text) SELECT last_insert_rowid(), \\"text/plain\\", \\"{clean_content[:500]}\\";' | sqlite3 /data/data/com.android.providers.telephony/databases/mmssms.db"'''

                part_result = subprocess.run(part_cmd, shell=True, capture_output=True, text=True)

                if part_result.returncode == 0:
                    print("✓ Content part inserted successfully")
                    print("✓ Complete MMS injection finished!")
                    return True
                else:
                    print("✗ Content part insertion failed")
            else:
                print("✗ Address insertion failed")
        else:
            print("✗ MMS record insertion failed")
            print(f"Error: {result.stderr}")

    except Exception as e:
        print(f"Exception: {e}")

    return False

def refresh_messages_app():
    """Force refresh Messages app"""
    try:
        # Close Messages app
        subprocess.run(['adb', 'shell', 'am', 'force-stop', 'com.google.android.apps.messaging'],
                      capture_output=True)
        time.sleep(1)

        # Restart Messages app
        subprocess.run(['adb', 'shell', 'am', 'start', '-n',
                       'com.google.android.apps.messaging/.ui.ConversationListActivity'],
                      capture_output=True)

        print("Messages app refreshed")
        return True
    except Exception as e:
        print(f"Error refreshing app: {e}")
        return False

if __name__ == "__main__":
    print("=== Simple MMS Injection Test ===")

    if inject_mms_simple():
        print("\nRefreshing Messages app...")
        refresh_messages_app()
        print("\nCheck Messages app for new MMS!")
    else:
        print("MMS injection failed")
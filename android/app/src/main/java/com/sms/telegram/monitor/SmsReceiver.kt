package com.sms.telegram.monitor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import android.telephony.SmsMessage
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.*

class SmsReceiver : BroadcastReceiver() {
    
    private val client = OkHttpClient()
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Telephony.Sms.Intents.SMS_RECEIVED_ACTION) {
            val sharedPreferences = context.getSharedPreferences(MainActivity.PREF_NAME, Context.MODE_PRIVATE)
            val isMonitoringEnabled = sharedPreferences.getBoolean(MainActivity.PREF_MONITORING_ENABLED, false)
            
            if (!isMonitoringEnabled) {
                Log.d("SmsReceiver", "모니터링이 비활성화되어 있습니다")
                return
            }
            
            val botToken = sharedPreferences.getString(MainActivity.PREF_BOT_TOKEN, "")
            val chatId = sharedPreferences.getString(MainActivity.PREF_CHAT_ID, "")
            val smsMode = sharedPreferences.getString(MainActivity.PREF_SMS_MODE, "all")
            val keywordListString = sharedPreferences.getString(MainActivity.PREF_KEYWORD_LIST, "")
            
            if (botToken.isNullOrEmpty() || chatId.isNullOrEmpty()) {
                Log.e("SmsReceiver", "텔레그램 설정이 완료되지 않았습니다")
                return
            }
            
            val messages = Telephony.Sms.Intents.getMessagesFromIntent(intent)
            
            if (messages.isNotEmpty()) {
                // 멀티파트 SMS를 하나로 합치기
                val sender = messages[0].displayOriginatingAddress ?: "알 수 없음"
                val fullBody = messages.joinToString("") { it.messageBody ?: "" }
                val timestamp = messages[0].timestampMillis
                
                Log.d("SmsReceiver", "SMS 수신 - 발신자: $sender, 파트 수: ${messages.size}, 전체 내용: $fullBody")
                
                // SMS 전송 방식에 따른 필터링
                var shouldSend = false
                when (smsMode) {
                    "all" -> {
                        // 모든 SMS 전송
                        Log.d("SmsReceiver", "모든 SMS 전송 모드 - 전송 진행")
                        val mainActivity = getCurrentActivity(context) as? MainActivity
                        mainActivity?.addLog("📱 모든 SMS 전송: $sender")
                        shouldSend = true
                    }
                    "keyword" -> {
                        // 키워드 필터링 모드
                        if (keywordListString.isNullOrEmpty()) {
                            Log.d("SmsReceiver", "키워드가 설정되지 않음 - 차단")
                            val mainActivity = getCurrentActivity(context) as? MainActivity
                            mainActivity?.addLog("🚫 키워드 미설정으로 차단: $sender")
                            shouldSend = false
                        } else {
                            val keywordList = keywordListString.split(",").filter { it.isNotBlank() }
                            val messageContainsKeyword = keywordList.any { keyword ->
                                fullBody.contains(keyword.trim(), ignoreCase = true)
                            }
                            
                            if (!messageContainsKeyword) {
                                Log.d("SmsReceiver", "키워드 매칭되지 않음 - 차단. 키워드: $keywordListString")
                                val mainActivity = getCurrentActivity(context) as? MainActivity
                                mainActivity?.addLog("🚫 키워드 불일치로 차단: $sender")
                                shouldSend = false
                            } else {
                                Log.d("SmsReceiver", "키워드 매칭됨 - 전송 진행. 매칭된 키워드: ${keywordList.find { fullBody.contains(it.trim(), ignoreCase = true) }}")
                                val mainActivity = getCurrentActivity(context) as? MainActivity
                                val matchedKeyword = keywordList.find { fullBody.contains(it.trim(), ignoreCase = true) }
                                mainActivity?.addLog("✅ 키워드 매칭 ('$matchedKeyword'): $sender")
                                shouldSend = true
                            }
                        }
                    }
                    else -> {
                        // 기본값은 모든 SMS 전송
                        Log.d("SmsReceiver", "기본 모드 - 모든 SMS 전송")
                        shouldSend = true
                    }
                }
                
                // 텔레그램으로 전송
                if (shouldSend) {
                    CoroutineScope(Dispatchers.IO).launch {
                        sendSmsToTelegram(context, botToken, chatId, sender, fullBody, timestamp)
                    }
                }
            }
        }
    }
    
    private suspend fun sendSmsToTelegram(
        context: Context,
        botToken: String, 
        chatId: String, 
        sender: String, 
        body: String, 
        timestamp: Long
    ) {
        try {
            val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
            val formattedDate = dateFormat.format(Date(timestamp))
            
            val message = """
발신자: <code>$sender</code>
시간: <code>$formattedDate</code>

메시지:
<pre>$body</pre>
            """.trimIndent()
            
            val url = "https://api.telegram.org/bot$botToken/sendMessage"
            val formBody = FormBody.Builder()
                .add("chat_id", chatId)
                .add("text", message)
                .add("parse_mode", "HTML")
                .build()
            
            val request = Request.Builder()
                .url(url)
                .post(formBody)
                .build()
            
            val response = client.newCall(request).execute()
            
            if (response.isSuccessful) {
                Log.d("SmsReceiver", "텔레그램 전송 성공")
                
                // MainActivity에 로그 추가 (앱이 실행 중인 경우)
                val mainActivity = getCurrentActivity(context) as? MainActivity
                mainActivity?.addLog("📤 SMS 전송 완료: $sender")
                
            } else {
                Log.e("SmsReceiver", "텔레그램 전송 실패: ${response.code}")
                
                val mainActivity = getCurrentActivity(context) as? MainActivity
                mainActivity?.addLog("❌ 텔레그램 전송 실패: ${response.code}")
            }
            
        } catch (e: Exception) {
            Log.e("SmsReceiver", "SMS 전송 중 오류", e)
            
            val mainActivity = getCurrentActivity(context) as? MainActivity
            mainActivity?.addLog("❌ 전송 오류: ${e.message}")
        }
    }
    
    private fun getCurrentActivity(@Suppress("UNUSED_PARAMETER") context: Context): android.app.Activity? {
        // 현재 실행 중인 액티비티를 가져오는 유틸리티 함수
        // 실제 구현에서는 Application 클래스에서 현재 액티비티를 추적하는 것이 좋습니다
        return null
    }
}
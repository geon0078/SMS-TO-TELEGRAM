package com.sms.telegram.monitor

import android.Manifest
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.PowerManager
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.work.WorkManager
import com.sms.telegram.monitor.databinding.ActivityMainBinding
import com.google.android.flexbox.FlexboxLayout
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {
    
    private lateinit var binding: ActivityMainBinding
    private lateinit var sharedPreferences: SharedPreferences
    private val client = OkHttpClient()
    private val keywordList = mutableSetOf<String>()
    
    // Activity result launcher for battery optimization
    private val batteryOptimizationLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        // 배터리 최적화 설정 결과 처리
        // 결과를 특별히 처리할 필요는 없음
    }
    
    companion object {
        const val SMS_PERMISSION_REQUEST = 1001
        const val NOTIFICATION_PERMISSION_REQUEST = 1003
        const val BATTERY_OPTIMIZATION_REQUEST = 1002
        const val PREF_NAME = "sms_telegram_prefs"
        const val PREF_BOT_TOKEN = "bot_token"
        const val PREF_CHAT_ID = "chat_id"
        const val PREF_MONITORING_ENABLED = "monitoring_enabled"
        const val PREF_SMS_MODE = "sms_mode" // "all" or "keyword"
        const val PREF_KEYWORD_LIST = "keyword_list"
    }
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        
        sharedPreferences = getSharedPreferences(PREF_NAME, MODE_PRIVATE)
        
        setupUI()
        loadSavedSettings()
        updateStatus()
    }
    
    private fun setupUI() {
        // 연결 테스트 버튼
        binding.btnTestConnection.setOnClickListener {
            testTelegramConnection()
        }
        
        // 모니터링 스위치
        binding.switchMonitoring.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                if (checkPermissions()) {
                    startMonitoring()
                } else {
                    binding.switchMonitoring.isChecked = false
                    requestPermissions()
                }
            } else {
                stopMonitoring()
            }
        }
        
        // 권한 요청 버튼
        binding.btnRequestPermissions.setOnClickListener {
            requestPermissions()
        }
        
        // 배터리 최적화 해제 버튼
        binding.btnBatteryOptimization.setOnClickListener {
            requestBatteryOptimization()
        }
        
        // 로그 지우기 버튼
        binding.btnClearLog.setOnClickListener {
            binding.textLog.text = "로그가 지워졌습니다.\n"
        }
        
        // SMS 전송 방식 라디오 그룹
        binding.radioGroupSmsMode.setOnCheckedChangeListener { _, checkedId ->
            when (checkedId) {
                binding.radioAllSms.id -> {
                    binding.layoutKeywordManagement.visibility = android.view.View.GONE
                    addLog("📱 모든 SMS 전송 모드로 변경")
                }
                binding.radioKeywordSms.id -> {
                    binding.layoutKeywordManagement.visibility = android.view.View.VISIBLE
                    addLog("🔍 키워드 인식 전송 모드로 변경")
                }
            }
            saveSettings()
        }
        
        // 키워드 추가 버튼
        binding.btnAddKeyword.setOnClickListener {
            addKeyword()
        }
        
        // 키워드 입력란에서 엔터키 처리
        binding.editNewKeyword.setOnEditorActionListener { _, _, _ ->
            addKeyword()
            true
        }
    }
    
    private fun loadSavedSettings() {
        binding.editBotToken.setText(sharedPreferences.getString(PREF_BOT_TOKEN, ""))
        binding.editChatId.setText(sharedPreferences.getString(PREF_CHAT_ID, ""))
        binding.switchMonitoring.isChecked = sharedPreferences.getBoolean(PREF_MONITORING_ENABLED, false)
        
        // SMS 전송 방식 로드
        val smsMode = sharedPreferences.getString(PREF_SMS_MODE, "all")
        if (smsMode == "keyword") {
            binding.radioKeywordSms.isChecked = true
            binding.layoutKeywordManagement.visibility = android.view.View.VISIBLE
        } else {
            binding.radioAllSms.isChecked = true
            binding.layoutKeywordManagement.visibility = android.view.View.GONE
        }
        
        // 키워드 목록 로드
        val keywordsString = sharedPreferences.getString(PREF_KEYWORD_LIST, "")
        if (!keywordsString.isNullOrEmpty()) {
            keywordList.clear()
            keywordList.addAll(keywordsString.split(",").filter { it.isNotBlank() })
            updateKeywordChips()
        }
    }
    
    private fun saveSettings() {
        with(sharedPreferences.edit()) {
            putString(PREF_BOT_TOKEN, binding.editBotToken.text.toString().trim())
            putString(PREF_CHAT_ID, binding.editChatId.text.toString().trim())
            putBoolean(PREF_MONITORING_ENABLED, binding.switchMonitoring.isChecked)
            
            // SMS 전송 방식 저장
            val smsMode = if (binding.radioKeywordSms.isChecked) "keyword" else "all"
            putString(PREF_SMS_MODE, smsMode)
            
            // 키워드 목록 저장
            putString(PREF_KEYWORD_LIST, keywordList.joinToString(","))
            
            apply()
        }
    }
    
    private fun addKeyword() {
        val newKeyword = binding.editNewKeyword.text.toString().trim()
        if (newKeyword.isNotEmpty() && !keywordList.contains(newKeyword)) {
            keywordList.add(newKeyword)
            binding.editNewKeyword.text?.clear()
            updateKeywordChips()
            saveSettings()
            addLog("✅ 키워드 추가됨: '$newKeyword'")
        } else if (keywordList.contains(newKeyword)) {
            showToast("이미 등록된 키워드입니다")
        } else {
            showToast("키워드를 입력해주세요")
        }
    }
    
    private fun removeKeyword(keyword: String) {
        keywordList.remove(keyword)
        updateKeywordChips()
        saveSettings()
        addLog("❌ 키워드 제거됨: '$keyword'")
    }
    
    private fun updateKeywordChips() {
        binding.flexboxKeywords.removeAllViews()
        
        for (keyword in keywordList) {
            val chip = Chip(this)
            chip.text = keyword
            chip.isCloseIconVisible = true
            chip.setOnCloseIconClickListener {
                removeKeyword(keyword)
            }
            binding.flexboxKeywords.addView(chip)
        }
    }
    
    private fun testTelegramConnection() {
        val botToken = binding.editBotToken.text.toString().trim()
        val chatId = binding.editChatId.text.toString().trim()
        
        if (botToken.isEmpty()) {
            showToast(getString(R.string.error_empty_token))
            return
        }
        
        if (chatId.isEmpty()) {
            showToast(getString(R.string.error_empty_chat_id))
            return
        }
        
        addLog("텔레그램 연결 테스트 중...")
        
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val success = sendTelegramMessage(
                    botToken, 
                    chatId, 
                    "🎉 SMS to Telegram 앱에서 연결 테스트입니다!"
                )
                
                withContext(Dispatchers.Main) {
                    if (success) {
                        showToast(getString(R.string.connection_test_success))
                        addLog("✅ 텔레그램 연결 테스트 성공!")
                        saveSettings()
                    } else {
                        showToast(getString(R.string.connection_test_failed))
                        addLog("❌ 텔레그램 연결 테스트 실패")
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    showToast("연결 실패: ${e.message}")
                    addLog("❌ 연결 오류: ${e.message}")
                }
            }
        }
    }
    
    private suspend fun sendTelegramMessage(botToken: String, chatId: String, message: String): Boolean {
        return try {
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
            response.isSuccessful
        } catch (e: Exception) {
            false
        }
    }
    
    private fun checkPermissions(): Boolean {
        val smsPermissions = ContextCompat.checkSelfPermission(
            this, 
            Manifest.permission.RECEIVE_SMS
        ) == PackageManager.PERMISSION_GRANTED &&
        ContextCompat.checkSelfPermission(
            this, 
            Manifest.permission.READ_SMS
        ) == PackageManager.PERMISSION_GRANTED
        
        val notificationPermission = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
        
        return smsPermissions && notificationPermission
    }
    
    private fun requestPermissions() {
        val permissions = mutableListOf(
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.READ_SMS
        )
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }
        
        ActivityCompat.requestPermissions(
            this,
            permissions.toTypedArray(),
            SMS_PERMISSION_REQUEST
        )
    }
    
    private fun requestBatteryOptimization() {
        val intent = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS)
        intent.data = Uri.parse("package:$packageName")
        try {
            batteryOptimizationLauncher.launch(intent)
        } catch (e: Exception) {
            // 배터리 최적화 설정이 지원되지 않는 경우
            val intent2 = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            intent2.data = Uri.parse("package:$packageName")
            startActivity(intent2)
        }
    }
    
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        
        when (requestCode) {
            SMS_PERMISSION_REQUEST -> {
                if (grantResults.isNotEmpty() && 
                    grantResults.all { it == PackageManager.PERMISSION_GRANTED }) {
                    showToast(getString(R.string.sms_permission_granted))
                    addLog("✅ SMS 권한이 허용되었습니다")
                    updateStatus()
                } else {
                    showToast(getString(R.string.sms_permission_denied))
                    addLog("❌ SMS 권한이 거부되었습니다")
                    binding.switchMonitoring.isChecked = false
                }
            }
        }
    }
    
    private fun startMonitoring() {
        if (!checkPermissions()) {
            requestPermissions()
            return
        }
        
        val botToken = binding.editBotToken.text.toString().trim()
        val chatId = binding.editChatId.text.toString().trim()
        
        if (botToken.isEmpty() || chatId.isEmpty()) {
            showToast("텔레그램 설정을 먼저 완료해주세요")
            binding.switchMonitoring.isChecked = false
            return
        }
        
        saveSettings()
        
        // 포그라운드 서비스 시작
        try {
            val serviceIntent = Intent(this, SmsMonitorService::class.java)
            ContextCompat.startForegroundService(this, serviceIntent)
        } catch (e: Exception) {
            showToast("서비스 시작 실패: ${e.message}")
            addLog("❌ 서비스 시작 실패: ${e.message}")
            binding.switchMonitoring.isChecked = false
            return
        }
        
        addLog("📱 SMS 모니터링이 시작되었습니다")
        updateStatus()
    }
    
    private fun stopMonitoring() {
        saveSettings()
        
        // 서비스 중지
        val serviceIntent = Intent(this, SmsMonitorService::class.java)
        stopService(serviceIntent)
        
        addLog("⏹️ SMS 모니터링이 중지되었습니다")
        updateStatus()
    }
    
    private fun updateStatus() {
        val isMonitoring = binding.switchMonitoring.isChecked
        val hasPermissions = checkPermissions()
        
        when {
            isMonitoring && hasPermissions -> {
                binding.textStatus.text = getString(R.string.status_active)
                binding.textStatus.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_active)
                )
            }
            !hasPermissions -> {
                binding.textStatus.text = "상태: 권한 필요"
                binding.textStatus.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_warning)
                )
            }
            else -> {
                binding.textStatus.text = getString(R.string.status_inactive)
                binding.textStatus.setBackgroundColor(
                    ContextCompat.getColor(this, R.color.status_inactive)
                )
            }
        }
    }
    
    fun addLog(message: String) {
        val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
        val logText = "[$timestamp] $message\n"
        binding.textLog.append(logText)
        
        // 스크롤을 맨 아래로
        binding.textLog.post {
            val scrollView = binding.textLog.parent as? androidx.core.widget.NestedScrollView
            scrollView?.fullScroll(android.view.View.FOCUS_DOWN)
        }
    }
    
    private fun showToast(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }
    
    override fun onResume() {
        super.onResume()
        updateStatus()
    }
    
    override fun onPause() {
        super.onPause()
        saveSettings()
    }
}
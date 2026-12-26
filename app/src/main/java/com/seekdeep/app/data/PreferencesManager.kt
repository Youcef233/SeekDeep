package com.seekdeep.app.data

import android.content.Context

class PreferencesManager(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getApiKey(): String = prefs.getString(KEY_API_KEY, "") ?: ""

    fun setApiKey(value: String) {
        prefs.edit().putString(KEY_API_KEY, value.trim()).apply()
    }

    fun getModel(): String = prefs.getString(KEY_MODEL, DEFAULT_MODEL) ?: DEFAULT_MODEL

    fun setModel(value: String) {
        prefs.edit().putString(KEY_MODEL, value).apply()
    }

    fun getSystemPrompt(): String =
        prefs.getString(KEY_SYSTEM_PROMPT, DEFAULT_SYSTEM_PROMPT) ?: DEFAULT_SYSTEM_PROMPT

    fun setSystemPrompt(value: String) {
        prefs.edit().putString(KEY_SYSTEM_PROMPT, value.trim()).apply()
    }

    companion object {
        private const val PREFS_NAME = "seekdeep_prefs"
        private const val KEY_API_KEY = "api_key"
        private const val KEY_MODEL = "model"
        private const val KEY_SYSTEM_PROMPT = "system_prompt"

        const val MODEL_CHAT = "deepseek-chat"
        const val MODEL_REASONER = "deepseek-reasoner"
        const val DEFAULT_MODEL = MODEL_CHAT
        const val DEFAULT_SYSTEM_PROMPT = "أنت مساعد ذكي ومفيد تتحدث العربية بطلاقة ووضوح."
    }
}

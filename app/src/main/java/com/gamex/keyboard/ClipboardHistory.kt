package com.gamex.keyboard

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class ClipboardItem(
    val text: String,
    val isPinned: Boolean,
    val timestamp: Long
)

class ClipboardHistory(context: Context) {

    companion object {
        private const val PREFS_NAME = "gamex_clipboard_history"
        private const val HISTORY_KEY = "items"
        private const val MAX_ITEMS = 20
    }

    private val appContext = context.applicationContext
    private val preferences = appContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    private val systemClipboard = appContext.getSystemService(
        Context.CLIPBOARD_SERVICE
    ) as ClipboardManager

    private val clipListener = ClipboardManager.OnPrimaryClipChangedListener {
        captureCurrentClip()
    }

    fun startMonitoring() {
        systemClipboard.addPrimaryClipChangedListener(clipListener)
        captureCurrentClip()
    }

    fun stopMonitoring() {
        systemClipboard.removePrimaryClipChangedListener(clipListener)
    }

    fun getItems(): List<ClipboardItem> {
        val savedData = preferences.getString(HISTORY_KEY, "[]") ?: "[]"
        return try {
            val array = JSONArray(savedData)
            buildList {
                for (index in 0 until array.length()) {
                    val item = array.optJSONObject(index) ?: continue
                    val text = item.optString("text")
                    if (text.isNotBlank()) {
                        add(
                            ClipboardItem(
                                text = text,
                                isPinned = item.optBoolean("pinned", false),
                                timestamp = item.optLong("timestamp", 0L)
                            )
                        )
                    }
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun add(text: String) {
        if (text.isBlank()) return

        val items = getItems().toMutableList()
        val existing = items.firstOrNull { it.text == text }
        items.removeAll { it.text == text }

        if (existing == null && items.size >= MAX_ITEMS) {
            val oldestUnpinned = items.indexOfLast { !it.isPinned }
            if (oldestUnpinned == -1) return
            items.removeAt(oldestUnpinned)
        }

        items.add(
            0,
            ClipboardItem(
                text = text,
                isPinned = existing?.isPinned ?: false,
                timestamp = System.currentTimeMillis()
            )
        )
        saveItems(items)
    }

    fun togglePin(text: String) {
        val items = getItems().map { item ->
            if (item.text == text) {
                item.copy(isPinned = !item.isPinned)
            } else {
                item
            }
        }
        saveItems(items)
    }

    fun delete(text: String) {
        saveItems(getItems().filterNot { it.text == text })
    }

    fun clearUnpinned() {
        saveItems(getItems().filter { it.isPinned })
    }

    fun clearAll() {
        preferences.edit().remove(HISTORY_KEY).apply()
    }

    private fun captureCurrentClip() {
        val clip: ClipData = systemClipboard.primaryClip ?: return
        if (clip.itemCount == 0) return

        val text = clip.getItemAt(0)
            .coerceToText(appContext)
            ?.toString()
            ?: return

        add(text)
    }

    private fun saveItems(items: List<ClipboardItem>) {
        val array = JSONArray()
        items.forEach { item ->
            array.put(
                JSONObject().apply {
                    put("text", item.text)
                    put("pinned", item.isPinned)
                    put("timestamp", item.timestamp)
                }
            )
        }
        preferences.edit().putString(HISTORY_KEY, array.toString()).apply()
    }
}

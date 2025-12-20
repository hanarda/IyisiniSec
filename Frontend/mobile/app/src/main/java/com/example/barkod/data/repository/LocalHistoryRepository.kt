package com.example.barkod.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.barkod.data.model.ComparisonHistoryItem
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

class LocalHistoryRepository(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("comparison_history", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val historyKey = "history_items"

    fun getHistory(): List<ComparisonHistoryItem> {
        val json = prefs.getString(historyKey, null) ?: return emptyList()
        val type = object : TypeToken<List<ComparisonHistoryItem>>() {}.type
        return gson.fromJson(json, type)
    }

    fun saveHistoryItem(item: ComparisonHistoryItem) {
        val currentHistory = getHistory().toMutableList()
        currentHistory.add(0, item)
        saveHistoryList(currentHistory)
    }

    fun deleteHistoryItem(itemId: String) {
        val currentHistory = getHistory().toMutableList()
        val itemToRemove = currentHistory.find { it.id == itemId }
        if (itemToRemove != null) {
            currentHistory.remove(itemToRemove)
            saveHistoryList(currentHistory)
        }
    }

    fun cleanupOldHistory(daysToKeep: Int) {
        val cutoffTime = System.currentTimeMillis() - (daysToKeep * 24 * 60 * 60 * 1000L)
        val currentHistory = getHistory()
        val filteredHistory = currentHistory.filter { it.timestamp >= cutoffTime }
        
        if (filteredHistory.size != currentHistory.size) {
            saveHistoryList(filteredHistory)
        }
    }

    private fun saveHistoryList(list: List<ComparisonHistoryItem>) {
        val json = gson.toJson(list)
        prefs.edit().putString(historyKey, json).apply()
    }

    fun clearHistory() {
        prefs.edit().remove(historyKey).apply()
    }
}

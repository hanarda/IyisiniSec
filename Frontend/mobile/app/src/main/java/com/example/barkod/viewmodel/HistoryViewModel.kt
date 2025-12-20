package com.example.barkod.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.barkod.data.model.ComparisonHistoryItem
import com.example.barkod.data.repository.LocalHistoryRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class HistoryFilter {
    ALL, DAYS_1, DAYS_7, DAYS_15
}

class HistoryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = LocalHistoryRepository(application)

    private val _history = MutableStateFlow<List<ComparisonHistoryItem>>(emptyList())
    private val _allHistory = MutableStateFlow<List<ComparisonHistoryItem>>(emptyList()) // Keep full list
    val history: StateFlow<List<ComparisonHistoryItem>> = _history

    private val _currentFilter = MutableStateFlow(HistoryFilter.ALL)
    val currentFilter: StateFlow<HistoryFilter> = _currentFilter.asStateFlow()

    init {
        // Cleanup old history on init (keep 15 days max by default/requirement)
        repository.cleanupOldHistory(15)
        loadHistory()
    }

    fun loadHistory() {
        val list = repository.getHistory()
        _allHistory.value = list
        applyFilter(_currentFilter.value)
    }

    fun deleteItem(item: ComparisonHistoryItem) {
        repository.deleteHistoryItem(item.id)
        loadHistory()
    }

    fun setFilter(filter: HistoryFilter) {
        _currentFilter.value = filter
        applyFilter(filter)
    }

    private fun applyFilter(filter: HistoryFilter) {
        val fullList = _allHistory.value
        val now = System.currentTimeMillis()
        val oneDayMs = 24 * 60 * 60 * 1000L

        _history.value = when (filter) {
            HistoryFilter.ALL -> fullList
            HistoryFilter.DAYS_1 -> fullList.filter { it.timestamp >= now - oneDayMs }
            HistoryFilter.DAYS_7 -> fullList.filter { it.timestamp >= now - (7 * oneDayMs) }
            HistoryFilter.DAYS_15 -> fullList.filter { it.timestamp >= now - (15 * oneDayMs) }
        }
    }
    
    fun clearHistory() {
        repository.clearHistory()
        loadHistory()
    }
}

package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.TransactionEntity
import com.example.data.TransactionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

class ExpenseViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: TransactionRepository

    val transactions: StateFlow<List<TransactionEntity>>

    // Custom Category Management States
    private val _expenseCategories = MutableStateFlow(listOf("Food", "Fuel", "Bills", "Groceries", "Shopping", "Misc"))
    val expenseCategories: StateFlow<List<String>> = _expenseCategories.asStateFlow()

    private val _incomeCategories = MutableStateFlow(listOf("Salary", "Business", "Interest", "Gift", "Other"))
    val incomeCategories: StateFlow<List<String>> = _incomeCategories.asStateFlow()

    // Action counter for AdMob Interstitial simulation
    private val _actionCounter = MutableStateFlow(0)
    val actionCounter: StateFlow<Int> = _actionCounter.asStateFlow()

    private val _showInterstitialDialog = MutableStateFlow(false)
    val showInterstitialDialog: StateFlow<Boolean> = _showInterstitialDialog.asStateFlow()

    init {
        val transactionDao = AppDatabase.getDatabase(application).transactionDao()
        repository = TransactionRepository(transactionDao)
        transactions = repository.allTransactions
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )
    }

    fun addCategory(type: String, name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        if (type == "EXPENSE") {
            val current = _expenseCategories.value
            if (!current.contains(trimmed)) {
                _expenseCategories.value = current + trimmed
            }
        } else if (type == "INCOME") {
            val current = _incomeCategories.value
            if (!current.contains(trimmed)) {
                _incomeCategories.value = current + trimmed
            }
        }
    }

    fun addTransaction(
        type: String,
        category: String,
        personName: String?,
        amount: Double,
        date: Long,
        dueDate: Long?,
        paymentMode: String,
        note: String?
    ) {
        viewModelScope.launch {
            val entity = TransactionEntity(
                type = type,
                category = category,
                personName = personName?.takeIf { it.isNotBlank() },
                amount = amount,
                date = date,
                dueDate = dueDate,
                paymentMode = paymentMode,
                note = note?.takeIf { it.isNotBlank() },
                isSettled = false
            )
            repository.insert(entity)
            triggerAdMobCheck()
        }
    }

    fun updateTransaction(transaction: TransactionEntity) {
        viewModelScope.launch {
            repository.update(transaction)
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.delete(id)
        }
    }

    fun updateSettledStatus(id: Long, isSettled: Boolean) {
        viewModelScope.launch {
            repository.updateSettledStatus(id, isSettled)
        }
    }

    private fun triggerAdMobCheck() {
        val current = _actionCounter.value + 1
        _actionCounter.value = current
        if (current % 3 == 0) {
            _showInterstitialDialog.value = true
        }
    }

    fun dismissInterstitial() {
        _showInterstitialDialog.value = false
    }

    // Backup & Restore JSON
    fun exportJsonData(): String {
        val list = transactions.value
        val jsonArray = JSONArray()
        for (t in list) {
            val obj = JSONObject().apply {
                put("id", t.id)
                put("type", t.type)
                put("category", t.category)
                put("personName", t.personName ?: "")
                put("amount", t.amount)
                put("date", t.date)
                put("dueDate", t.dueDate ?: 0L)
                put("paymentMode", t.paymentMode)
                put("note", t.note ?: "")
                put("isSettled", t.isSettled)
            }
            jsonArray.put(obj)
        }
        return jsonArray.toString(2)
    }

    fun importJsonData(jsonString: String, onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            try {
                val jsonArray = JSONArray(jsonString)
                for (i in 0 until jsonArray.length()) {
                    val obj = jsonArray.getJSONObject(i)
                    val entity = TransactionEntity(
                        type = obj.optString("type", "EXPENSE"),
                        category = obj.optString("category", "Misc"),
                        personName = obj.optString("personName").takeIf { !it.isNullOrBlank() },
                        amount = obj.optDouble("amount", 0.0),
                        date = obj.optLong("date", System.currentTimeMillis()),
                        dueDate = obj.optLong("dueDate").takeIf { it > 0L },
                        paymentMode = obj.optString("paymentMode", "Cash"),
                        note = obj.optString("note").takeIf { !it.isNullOrBlank() },
                        isSettled = obj.optBoolean("isSettled", false)
                    )
                    repository.insert(entity)
                }
                onResult(true, "Data imported successfully!")
            } catch (e: Exception) {
                onResult(false, "Import failed: ${e.localizedMessage}")
            }
        }
    }

    fun exportCsvData(): String {
        val list = transactions.value
        val sb = StringBuilder()
        sb.append("ID,Type,Category,Person,Amount,Date,PaymentMode,Note,IsSettled\n")
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        for (t in list) {
            val dateStr = sdf.format(Date(t.date))
            sb.append("${t.id},${t.type},${t.category},\"${t.personName ?: ""}\",${t.amount},$dateStr,${t.paymentMode},\"${t.note ?: ""}\",${t.isSettled}\n")
        }
        return sb.toString()
    }
}

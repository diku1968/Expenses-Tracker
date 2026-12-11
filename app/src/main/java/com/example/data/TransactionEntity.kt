package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val type: String, // "EXPENSE", "INCOME", "GIVEN", "RECEIVED"
    val category: String, // e.g. "Food", "Salary", etc.
    val personName: String?, // For Udhar Given / Received
    val amount: Double,
    val date: Long, // timestamp in millis
    val dueDate: Long?, // optional due date for Udhar
    val paymentMode: String, // "Cash", "UPI", "Bank Transfer"
    val note: String?,
    val isSettled: Boolean = false
)

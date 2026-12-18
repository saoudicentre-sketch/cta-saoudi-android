package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "workers")
data class WorkerEntity(
    @PrimaryKey val id: String,
    val name: String,
    val role: String,
    val badge: String = "",
    val startTime: String = "07:00",
    val endTime: String = "17:00",
    val sortOrder: Int = 0
)

@Entity(tableName = "month_headers")
data class MonthHeaderEntity(
    @PrimaryKey val monthKey: String,
    val carriedIn: Double = 0.0,
    val carriedOut: Double = 0.0,
    val ifu: Double = 0.0,
    val g50: Double = 0.0,
    val taxe: Double = 0.0,
    val tpf: Double = 0.0,
    val cnas: Double = 0.0,
    val casnos: Double = 0.0,
    val irg: Double = 0.0,
    val pvVignettes: Double = 0.0,
    val fines: Double = 0.0,
    val other: Double = 0.0,
    val remark: String = "",
    val updatedAt: String = ""
)

@Entity(tableName = "worker_month_finance", primaryKeys = ["monthKey", "workerId"])
data class WorkerMonthFinanceEntity(
    val monthKey: String,
    val workerId: String,
    val salary: Double = 0.0,
    val advance: Double = 0.0
)

@Entity(tableName = "daily_incomes")
data class DailyIncomeEntity(
    @PrimaryKey val id: String,
    val monthKey: String,
    val date: String,
    val source: String,
    val note: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_expenses")
data class DailyExpenseEntity(
    @PrimaryKey val id: String,
    val monthKey: String,
    val date: String,
    val label: String,
    val amount: Double,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val agencyName: String,
    val cloudUrl: String,
    val defaultStartTime: String,
    val defaultEndTime: String,
    val graceMinutes: Int,
    val currentMonth: String
)

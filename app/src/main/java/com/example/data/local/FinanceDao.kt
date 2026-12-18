package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface FinanceDao {
    @Query("SELECT * FROM workers ORDER BY sortOrder ASC")
    fun observeWorkers(): Flow<List<WorkerEntity>>

    @Query("SELECT * FROM workers ORDER BY sortOrder ASC")
    suspend fun getWorkersOnce(): List<WorkerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorker(worker: WorkerEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkers(workers: List<WorkerEntity>)

    @Query("DELETE FROM workers")
    suspend fun clearWorkers()

    @Query("SELECT * FROM month_headers ORDER BY monthKey ASC")
    fun observeMonthHeaders(): Flow<List<MonthHeaderEntity>>

    @Query("SELECT * FROM month_headers WHERE monthKey = :monthKey LIMIT 1")
    suspend fun getMonthHeader(monthKey: String): MonthHeaderEntity?

    @Query("SELECT * FROM month_headers ORDER BY monthKey ASC")
    suspend fun getAllMonthHeadersOnce(): List<MonthHeaderEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertMonthHeader(header: MonthHeaderEntity)

    @Query("SELECT * FROM worker_month_finance")
    fun observeAllWorkerMonthFinance(): Flow<List<WorkerMonthFinanceEntity>>

    @Query("SELECT * FROM worker_month_finance WHERE monthKey = :monthKey")
    suspend fun getWorkerMonthFinanceOnce(monthKey: String): List<WorkerMonthFinanceEntity>

    @Query("SELECT * FROM worker_month_finance")
    suspend fun getAllWorkerMonthFinanceOnce(): List<WorkerMonthFinanceEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkerMonthFinance(entry: WorkerMonthFinanceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWorkerMonthFinances(entries: List<WorkerMonthFinanceEntity>)

    @Query("DELETE FROM worker_month_finance WHERE monthKey = :monthKey")
    suspend fun clearWorkerMonthFinance(monthKey: String)

    @Query("SELECT * FROM daily_incomes ORDER BY date DESC, createdAt DESC")
    fun observeAllDailyIncomes(): Flow<List<DailyIncomeEntity>>

    @Query("SELECT * FROM daily_incomes WHERE monthKey = :monthKey")
    suspend fun getDailyIncomesForMonthOnce(monthKey: String): List<DailyIncomeEntity>

    @Query("SELECT * FROM daily_incomes")
    suspend fun getAllDailyIncomesOnce(): List<DailyIncomeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyIncome(entry: DailyIncomeEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyIncomes(entries: List<DailyIncomeEntity>)

    @Query("DELETE FROM daily_incomes WHERE id = :id")
    suspend fun deleteDailyIncomeById(id: String)

    @Query("DELETE FROM daily_incomes WHERE monthKey = :monthKey")
    suspend fun clearDailyIncomesForMonth(monthKey: String)

    @Query("SELECT * FROM daily_expenses ORDER BY date DESC, createdAt DESC")
    fun observeAllDailyExpenses(): Flow<List<DailyExpenseEntity>>

    @Query("SELECT * FROM daily_expenses WHERE monthKey = :monthKey")
    suspend fun getDailyExpensesForMonthOnce(monthKey: String): List<DailyExpenseEntity>

    @Query("SELECT * FROM daily_expenses")
    suspend fun getAllDailyExpensesOnce(): List<DailyExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyExpense(entry: DailyExpenseEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyExpenses(entries: List<DailyExpenseEntity>)

    @Query("DELETE FROM daily_expenses WHERE id = :id")
    suspend fun deleteDailyExpenseById(id: String)

    @Query("DELETE FROM daily_expenses WHERE monthKey = :monthKey")
    suspend fun clearDailyExpensesForMonth(monthKey: String)

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettingsOnce(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: AppSettingsEntity)

    @Transaction
    suspend fun replaceMonthData(
        header: MonthHeaderEntity,
        workerFinances: List<WorkerMonthFinanceEntity>,
        incomes: List<DailyIncomeEntity>,
        expenses: List<DailyExpenseEntity>
    ) {
        upsertMonthHeader(header)
        clearWorkerMonthFinance(header.monthKey)
        if (workerFinances.isNotEmpty()) upsertWorkerMonthFinances(workerFinances)
        clearDailyIncomesForMonth(header.monthKey)
        if (incomes.isNotEmpty()) insertDailyIncomes(incomes)
        clearDailyExpensesForMonth(header.monthKey)
        if (expenses.isNotEmpty()) insertDailyExpenses(expenses)
    }
}

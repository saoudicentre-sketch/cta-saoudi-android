package com.example.data.model

import kotlin.math.max

data class Worker(
    val id: String,
    val name: String,
    val role: String,
    val badge: String = "",
    val startTime: String = "07:00",
    val endTime: String = "17:00"
)

data class WorkerFinance(
    val salary: Double = 0.0,
    val advance: Double = 0.0
)

data class TaxesData(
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
    val remark: String = ""
)

enum class DailyIncomeSource(val wireValue: String, val shortLabel: String, val labelAr: String) {
    CAISSE("caisse", "Caisse", "Caisse (الفحص/الصندوق)"),
    PLASTIFIEUSE("plastifieuse", "Plastifieuse", "Plastifieuse (آلة التغليف)");

    companion object {
        fun fromWire(value: String?): DailyIncomeSource =
            if (value == "plastifieuse") PLASTIFIEUSE else CAISSE
    }
}

data class DailyIncomeEntry(
    val id: String,
    val date: String,
    val source: DailyIncomeSource,
    val note: String,
    val amount: Double
)

data class DailyExpenseEntry(
    val id: String,
    val date: String,
    val label: String,
    val amount: Double
)

data class MonthFinance(
    val monthKey: String,
    val carriedIn: Double = 0.0,
    val carriedOut: Double = 0.0,
    val workerFinance: Map<String, WorkerFinance> = emptyMap(),
    val taxes: TaxesData = TaxesData(),
    val dailyIncomes: List<DailyIncomeEntry> = emptyList(),
    val manualExpenses: List<DailyExpenseEntry> = emptyList(),
    val updatedAt: String = ""
)

data class SharedSettings(
    val agencyName: String = "C.T.A.SAOUDI - وكالة المراقبة التقنية للسيارات (بن مهيدي، الطارف)",
    val cloudUrl: String = DEFAULT_CLOUD_SYNC_URL,
    val defaultStartTime: String = "07:00",
    val defaultEndTime: String = "17:00",
    val graceMinutes: Int = 10
) {
    companion object {
        const val DEFAULT_CLOUD_SYNC_URL =
            "https://script.google.com/macros/s/AKfycbwOXYDV2pQ_s32o3wt5PSUxXr0DUPNvB1l-dVGOshKoV1QHYEoG5l81YMc2evJS6kJO6g/exec"
    }
}

val DEFAULT_WORKERS: List<Worker> = listOf(
    Worker(id = "w1", name = "عادل كانوني", role = "مراقب تقني"),
    Worker(id = "w2", name = "قشّابية شعيب", role = "مراقب تقني"),
    Worker(id = "w3", name = "دنش اكرم", role = "مراقب تقني"),
    Worker(id = "w4", name = "طاهري طيب", role = "إدارة واستقبال")
)

data class MonthTotals(
    val caisseTotal: Double,
    val plastTotal: Double,
    val monthIncome: Double,
    val carriedIn: Double,
    val totalAvailable: Double,
    val totalSalaries: Double,
    val totalAdvances: Double,
    val remainingForWorkers: Double,
    val taxes: TaxesData,
    val taxesOnly: Double,
    val finesTotal: Double,
    val manualExpensesTotal: Double,
    val dailyExpensesWithAdvances: Double,
    val totalOutflows: Double,
    val netCash: Double
)

fun computeMonthTotals(month: MonthFinance, workers: List<Worker>): MonthTotals {
    val caisseTotal = month.dailyIncomes
        .filter { it.source == DailyIncomeSource.CAISSE }
        .sumOf { it.amount }
    val plastTotal = month.dailyIncomes
        .filter { it.source != DailyIncomeSource.CAISSE }
        .sumOf { it.amount }
    val monthIncome = caisseTotal + plastTotal
    val carriedIn = month.carriedIn
    val totalAvailable = monthIncome + carriedIn

    var totalSalaries = 0.0
    var totalAdvances = 0.0
    val workerIds = workers.map { it.id }.toSet()
    workers.forEach { w ->
        val wf = month.workerFinance[w.id]
        totalSalaries += wf?.salary ?: 0.0
        totalAdvances += wf?.advance ?: 0.0
    }
    // Include any synced workerFinance entries for IDs not currently in worker list
    month.workerFinance.forEach { (id, wf) ->
        if (id !in workerIds) {
            totalSalaries += wf.salary
            totalAdvances += wf.advance
        }
    }

    val t = month.taxes
    val taxesOnly = t.ifu + t.g50 + t.taxe + t.tpf + t.cnas + t.casnos + t.irg + t.pvVignettes
    val finesTotal = t.fines + t.other
    val manualExpensesTotal = month.manualExpenses.sumOf { it.amount }
    val dailyExpensesWithAdvances = manualExpensesTotal + totalAdvances
    val totalOutflows = taxesOnly + finesTotal + dailyExpensesWithAdvances
    val netCash = totalAvailable - totalSalaries - totalOutflows

    return MonthTotals(
        caisseTotal = caisseTotal,
        plastTotal = plastTotal,
        monthIncome = monthIncome,
        carriedIn = carriedIn,
        totalAvailable = totalAvailable,
        totalSalaries = totalSalaries,
        totalAdvances = totalAdvances,
        remainingForWorkers = max(0.0, totalSalaries - totalAdvances),
        taxes = t,
        taxesOnly = taxesOnly,
        finesTotal = finesTotal,
        manualExpensesTotal = manualExpensesTotal,
        dailyExpensesWithAdvances = dailyExpensesWithAdvances,
        totalOutflows = totalOutflows,
        netCash = netCash
    )
}

enum class MainTab(val titleAr: String) {
    CHARTS("المنحنيات"),
    INCOMES("المداخيل"),
    SALARIES("الرواتب"),
    TAXES("الضرائب"),
    EXPENSES("المصاريف")
}

enum class ChartRangeMode(val labelAr: String, val monthsCount: Int?) {
    LAST_3("آخر 3 أشهر", 3),
    LAST_6("آخر 6 أشهر", 6),
    LAST_12("آخر 12 شهراً", 12),
    LAST_24("آخر 24 شهراً", 24),
    CUSTOM("تحديد يدوي", null)
}

data class PrintSelection(
    val summary: Boolean = true,
    val charts: Boolean = true,
    val incomes: Boolean = false,
    val salaries: Boolean = false,
    val taxes: Boolean = false,
    val expenses: Boolean = false
)

sealed interface SyncState {
    data class Synced(val message: String = "متزامن مع السحابة") : SyncState
    data class Syncing(val message: String = "جاري المزامنة...") : SyncState
    data class LocalOnly(val message: String = "محفوظ محلياً") : SyncState
}

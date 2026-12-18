package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChartRangeMode
import com.example.data.model.DEFAULT_WORKERS
import com.example.data.model.DailyIncomeSource
import com.example.data.model.MainTab
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.PrintSelection
import com.example.data.model.SharedSettings
import com.example.data.model.SyncState
import com.example.data.model.TaxesData
import com.example.data.model.Worker
import com.example.data.model.computeMonthTotals
import com.example.data.repository.FinanceRepository
import com.example.utils.FormatUtils
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Date

data class FinanceUiState(
    val showSplash: Boolean = true,
    val selectedTab: MainTab = MainTab.CHARTS,
    val currentMonth: String = FormatUtils.getCurrentMonthStr(),
    val selectedDay: String = FormatUtils.getTodayDayStr(),
    val chartRangeMode: ChartRangeMode = ChartRangeMode.LAST_6,
    val chartFromMonth: String = FormatUtils.shiftMonthStr(FormatUtils.getCurrentMonthStr(), -5),
    val chartToMonth: String = FormatUtils.getCurrentMonthStr(),
    val workers: List<Worker> = DEFAULT_WORKERS,
    val months: Map<String, MonthFinance> = emptyMap(),
    val settings: SharedSettings = SharedSettings(),
    val currentMonthData: MonthFinance = MonthFinance(FormatUtils.getCurrentMonthStr()),
    val currentTotals: MonthTotals = computeMonthTotals(MonthFinance(FormatUtils.getCurrentMonthStr()), DEFAULT_WORKERS),
    val syncState: SyncState = SyncState.LocalOnly("محفوظ محلياً"),
    val liveTime: String = FormatUtils.getTimeString(),
    val miniTime: String = FormatUtils.getShortTimeString(),
    val liveGregorianDate: String = FormatUtils.getGregorianDateAr(),
    val liveHijriDate: String = FormatUtils.getHijriDateAr(),
    val isAddWorkerDialogOpen: Boolean = false,
    val isPrintSelectorOpen: Boolean = false,
    val printSelection: PrintSelection = PrintSelection()
)

class FinanceViewModel(
    private val repository: FinanceRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FinanceUiState())
    val uiState: StateFlow<FinanceUiState> = _uiState.asStateFlow()

    private val _toastEvents = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastEvents: SharedFlow<String> = _toastEvents.asSharedFlow()

    private var saveDebounceJob: Job? = null
    private var hasUnsavedChanges = false

    init {
        startClockTicker()
        observeRepository()
        viewModelScope.launch {
            repository.ensureInitialized()
            pullFromCloud(silent = true)
        }
    }

    private fun startClockTicker() {
        viewModelScope.launch {
            while (isActive) {
                val now = Date()
                _uiState.update { state ->
                    state.copy(
                        liveTime = FormatUtils.getTimeString(now),
                        miniTime = FormatUtils.getShortTimeString(now),
                        liveGregorianDate = FormatUtils.getGregorianDateAr(now),
                        liveHijriDate = FormatUtils.getHijriDateAr(now)
                    )
                }
                delay(1000L)
            }
        }
    }

    private fun observeRepository() {
        viewModelScope.launch {
            repository.domainStateFlow.collect { domain ->
                val curMonthData = domain.months[domain.currentMonth]
                    ?: MonthFinance(monthKey = domain.currentMonth)
                val totals = computeMonthTotals(curMonthData, domain.workers)
                _uiState.update { state ->
                    state.copy(
                        currentMonth = domain.currentMonth,
                        workers = domain.workers,
                        months = domain.months,
                        settings = domain.settings,
                        currentMonthData = curMonthData,
                        currentTotals = totals
                    )
                }
            }
        }
    }

    fun dismissSplash() {
        _uiState.update { it.copy(showSplash = false) }
    }

    fun selectTab(tab: MainTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun setAddWorkerDialogOpen(open: Boolean) {
        _uiState.update { it.copy(isAddWorkerDialogOpen = open) }
    }

    fun setPrintSelectorOpen(open: Boolean) {
        _uiState.update { it.copy(isPrintSelectorOpen = open) }
    }

    fun updatePrintSelection(selection: PrintSelection) {
        _uiState.update { it.copy(printSelection = selection) }
    }

    fun selectDay(day: String) {
        _uiState.update { it.copy(selectedDay = day.padStart(2, '0')) }
    }

    fun selectMonth(monthKey: String) {
        viewModelScope.launch {
            repository.setCurrentMonth(monthKey)
        }
    }

    fun shiftMonth(delta: Int) {
        val target = FormatUtils.shiftMonthStr(_uiState.value.currentMonth, delta)
        selectMonth(target)
    }

    fun setChartRangeMode(mode: ChartRangeMode) {
        _uiState.update { state ->
            val from = if (mode == ChartRangeMode.CUSTOM && state.chartFromMonth.isBlank()) {
                FormatUtils.shiftMonthStr(state.currentMonth, -5)
            } else state.chartFromMonth
            val to = if (mode == ChartRangeMode.CUSTOM && state.chartToMonth.isBlank()) {
                state.currentMonth
            } else state.chartToMonth
            state.copy(chartRangeMode = mode, chartFromMonth = from, chartToMonth = to)
        }
    }

    fun setChartCustomRange(fromMonth: String, toMonth: String) {
        _uiState.update { it.copy(chartFromMonth = fromMonth, chartToMonth = toMonth) }
    }

    fun updateCarriedIn(amount: Double) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateCarriedIn(month, amount)
            scheduleCloudPush()
        }
    }

    fun updateTaxes(taxes: TaxesData) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateTaxes(month, taxes)
            scheduleCloudPush()
        }
    }

    fun updateWorkerFinance(workerId: String, salary: Double, advance: Double) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.updateWorkerFinance(month, workerId, salary, advance)
            scheduleCloudPush()
        }
    }

    fun addWorker(name: String, role: String, salary: Double) {
        val cleanName = name.trim()
        val cleanRole = role.trim().ifBlank { "عامل" }
        if (cleanName.isBlank()) return
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.addWorker(cleanName, cleanRole, salary, month)
            _uiState.update { it.copy(isAddWorkerDialogOpen = false) }
            pushNow(silent = true)
            _toastEvents.tryEmit("تمت إضافة العامل ($cleanName)")
        }
    }

    fun addDailyIncome(date: String, source: DailyIncomeSource, note: String, amount: Double) {
        if (amount <= 0.0) return
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.addDailyIncome(month, date, source, note.trim(), amount)
            scheduleCloudPush()
            _toastEvents.tryEmit("تمت إضافة المدخول")
        }
    }

    fun deleteDailyIncome(id: String) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.deleteDailyIncome(month, id)
            scheduleCloudPush()
        }
    }

    fun addManualExpense(date: String, label: String, amount: Double) {
        val cleanLabel = label.trim()
        if (cleanLabel.isBlank() || amount <= 0.0) return
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.addManualExpense(month, date, cleanLabel, amount)
            scheduleCloudPush()
            _toastEvents.tryEmit("تمت إضافة المصروف")
        }
    }

    fun deleteManualExpense(id: String) {
        val month = _uiState.value.currentMonth
        viewModelScope.launch {
            repository.deleteManualExpense(month, id)
            scheduleCloudPush()
        }
    }

    fun transferToNextMonth() {
        val state = _uiState.value
        val net = state.currentTotals.netCash
        viewModelScope.launch {
            val nextYm = repository.transferRemainingToNextMonth(state.currentMonth, net)
            pushNow(silent = false)
            _toastEvents.tryEmit("تم ترحيل ${FormatUtils.formatDZD(net)} إلى $nextYm")
        }
    }

    fun saveCloudUrl(url: String) {
        val clean = url.trim()
        viewModelScope.launch {
            repository.updateCloudUrl(clean)
            _toastEvents.tryEmit(if (clean.isNotBlank()) "تم حفظ رابط المزامنة" else "تم تفريغ رابط المزامنة")
        }
    }

    fun pullCloudNow(silent: Boolean = false) {
        viewModelScope.launch {
            pullFromCloud(silent)
        }
    }

    fun pushCloudNow(silent: Boolean = false) {
        viewModelScope.launch {
            pushNow(silent)
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            pushNow(silent = true)
            pullFromCloud(silent = false)
        }
    }

    suspend fun getExportJson(): String = repository.buildExportJson()

    fun importJson(jsonText: String) {
        viewModelScope.launch {
            val result = repository.importFromJson(jsonText)
            if (result.isSuccess) {
                _toastEvents.tryEmit("تم استيراد النسخة الاحتياطية")
            } else {
                _toastEvents.tryEmit("ملف JSON غير صالح")
            }
        }
    }

    private fun scheduleCloudPush() {
        hasUnsavedChanges = true
        _uiState.update { it.copy(syncState = SyncState.Syncing("جاري الرفع...")) }
        saveDebounceJob?.cancel()
        saveDebounceJob = viewModelScope.launch {
            delay(900L)
            pushNow(silent = true)
        }
    }

    private suspend fun pushNow(silent: Boolean) {
        saveDebounceJob?.cancel()
        val url = _uiState.value.settings.cloudUrl.trim()
        if (url.isBlank()) {
            _uiState.update { it.copy(syncState = SyncState.LocalOnly("محفوظ محلياً")) }
            if (!silent) _toastEvents.tryEmit("أضف رابط /exec في الإعدادات أولاً")
            return
        }
        _uiState.update { it.copy(syncState = SyncState.Syncing("جاري الرفع...")) }
        val result = repository.pushAllToCloud()
        if (result.isSuccess && result.getOrDefault(false)) {
            hasUnsavedChanges = false
            _uiState.update { it.copy(syncState = SyncState.Synced("متزامن مع السحابة")) }
            if (!silent) _toastEvents.tryEmit("تمت المزامنة مع السحابة")
        } else {
            _uiState.update { it.copy(syncState = SyncState.LocalOnly("محفوظ محلياً")) }
            if (!silent) _toastEvents.tryEmit("تعذر الاتصال؛ محفوظ محلياً")
        }
    }

    private suspend fun pullFromCloud(silent: Boolean) {
        val url = _uiState.value.settings.cloudUrl.trim()
        if (url.isBlank()) {
            if (!silent) _toastEvents.tryEmit("أضف رابط /exec في الإعدادات أولاً")
            return
        }
        _uiState.update { it.copy(syncState = SyncState.Syncing("جاري السحب...")) }
        val result = repository.pullAndMergeFromCloud()
        if (result.isSuccess) {
            hasUnsavedChanges = false
            _uiState.update { it.copy(syncState = SyncState.Synced("متزامن مع السحابة")) }
            if (!silent) _toastEvents.tryEmit("تم التحديث من السحابة")
        } else {
            _uiState.update { it.copy(syncState = SyncState.LocalOnly("محفوظ محلياً")) }
            if (!silent) _toastEvents.tryEmit("تعذر السحب من السحابة")
        }
    }

    class Factory(private val repository: FinanceRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinanceViewModel(repository) as T
        }
    }
}

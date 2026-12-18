package com.example.data.repository

import com.example.data.local.AppSettingsEntity
import com.example.data.local.DailyExpenseEntity
import com.example.data.local.DailyIncomeEntity
import com.example.data.local.FinanceDao
import com.example.data.local.MonthHeaderEntity
import com.example.data.local.WorkerEntity
import com.example.data.local.WorkerMonthFinanceEntity
import com.example.data.model.DEFAULT_WORKERS
import com.example.data.model.DailyExpenseEntry
import com.example.data.model.DailyIncomeEntry
import com.example.data.model.DailyIncomeSource
import com.example.data.model.MonthFinance
import com.example.data.model.SharedSettings
import com.example.data.model.TaxesData
import com.example.data.model.Worker
import com.example.data.model.WorkerFinance
import com.example.data.remote.CloudSnapshot
import com.example.data.remote.CloudSyncClient
import com.example.utils.FormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine

data class FinanceDomainState(
    val workers: List<Worker> = DEFAULT_WORKERS,
    val months: Map<String, MonthFinance> = emptyMap(),
    val settings: SharedSettings = SharedSettings(),
    val currentMonth: String = FormatUtils.getCurrentMonthStr()
)

class FinanceRepository(
    private val dao: FinanceDao,
    private val cloudClient: CloudSyncClient
) {
    val domainStateFlow: Flow<FinanceDomainState> = combine(
        dao.observeWorkers(),
        dao.observeMonthHeaders(),
        dao.observeAllWorkerMonthFinance(),
        dao.observeAllDailyIncomes(),
        dao.observeAllDailyExpenses(),
        dao.observeSettings()
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val workerEntities = values[0] as List<WorkerEntity>
        @Suppress("UNCHECKED_CAST")
        val headerEntities = values[1] as List<MonthHeaderEntity>
        @Suppress("UNCHECKED_CAST")
        val workerFinanceEntities = values[2] as List<WorkerMonthFinanceEntity>
        @Suppress("UNCHECKED_CAST")
        val dailyIncomeEntities = values[3] as List<DailyIncomeEntity>
        @Suppress("UNCHECKED_CAST")
        val dailyExpenseEntities = values[4] as List<DailyExpenseEntity>
        val settingsEntity = values[5] as AppSettingsEntity?

        val workers = workerEntities.map {
            Worker(
                id = it.id,
                name = it.name,
                role = it.role,
                badge = it.badge,
                startTime = it.startTime,
                endTime = it.endTime
            )
        }

        val wfByMonth = workerFinanceEntities.groupBy { it.monthKey }
        val incByMonth = dailyIncomeEntities.groupBy { it.monthKey }
        val expByMonth = dailyExpenseEntities.groupBy { it.monthKey }

        val monthKeys = (headerEntities.map { it.monthKey } +
            wfByMonth.keys + incByMonth.keys + expByMonth.keys).toSet()

        val headerMap = headerEntities.associateBy { it.monthKey }
        val months = monthKeys.associateWith { ym ->
            val h = headerMap[ym]
            val wf = wfByMonth[ym].orEmpty().associate {
                it.workerId to WorkerFinance(salary = it.salary, advance = it.advance)
            }
            val incomes = incByMonth[ym].orEmpty().map {
                DailyIncomeEntry(
                    id = it.id,
                    date = it.date,
                    source = DailyIncomeSource.fromWire(it.source),
                    note = it.note,
                    amount = it.amount
                )
            }
            val expenses = expByMonth[ym].orEmpty().map {
                DailyExpenseEntry(
                    id = it.id,
                    date = it.date,
                    label = it.label,
                    amount = it.amount
                )
            }
            MonthFinance(
                monthKey = ym,
                carriedIn = h?.carriedIn ?: 0.0,
                carriedOut = h?.carriedOut ?: 0.0,
                workerFinance = wf,
                taxes = TaxesData(
                    ifu = h?.ifu ?: 0.0,
                    g50 = h?.g50 ?: 0.0,
                    taxe = h?.taxe ?: 0.0,
                    tpf = h?.tpf ?: 0.0,
                    cnas = h?.cnas ?: 0.0,
                    casnos = h?.casnos ?: 0.0,
                    irg = h?.irg ?: 0.0,
                    pvVignettes = h?.pvVignettes ?: 0.0,
                    fines = h?.fines ?: 0.0,
                    other = h?.other ?: 0.0,
                    remark = h?.remark ?: ""
                ),
                dailyIncomes = incomes,
                manualExpenses = expenses,
                updatedAt = h?.updatedAt ?: ""
            )
        }

        val currentMonth = settingsEntity?.currentMonth?.ifBlank { FormatUtils.getCurrentMonthStr() }
            ?: FormatUtils.getCurrentMonthStr()

        val settings = if (settingsEntity != null) {
            SharedSettings(
                agencyName = settingsEntity.agencyName,
                cloudUrl = settingsEntity.cloudUrl.ifBlank { SharedSettings.DEFAULT_CLOUD_SYNC_URL },
                defaultStartTime = settingsEntity.defaultStartTime,
                defaultEndTime = settingsEntity.defaultEndTime,
                graceMinutes = settingsEntity.graceMinutes
            )
        } else {
            SharedSettings()
        }

        FinanceDomainState(
            workers = workers,
            months = months,
            settings = settings,
            currentMonth = currentMonth
        )
    }

    suspend fun ensureInitialized() {
        val currentSettings = dao.getSettingsOnce()
        val currentMonth = currentSettings?.currentMonth?.ifBlank { FormatUtils.getCurrentMonthStr() }
            ?: FormatUtils.getCurrentMonthStr()
        if (currentSettings == null) {
            val s = SharedSettings()
            dao.upsertSettings(
                AppSettingsEntity(
                    id = 1,
                    agencyName = s.agencyName,
                    cloudUrl = s.cloudUrl,
                    defaultStartTime = s.defaultStartTime,
                    defaultEndTime = s.defaultEndTime,
                    graceMinutes = s.graceMinutes,
                    currentMonth = currentMonth
                )
            )
        }
        if (dao.getWorkersOnce().isEmpty()) {
            dao.upsertWorkers(DEFAULT_WORKERS.mapIndexed { idx, w ->
                WorkerEntity(
                    id = w.id,
                    name = w.name,
                    role = w.role,
                    badge = w.badge,
                    startTime = w.startTime,
                    endTime = w.endTime,
                    sortOrder = idx
                )
            })
        }
        if (dao.getMonthHeader(currentMonth) == null) {
            dao.upsertMonthHeader(MonthHeaderEntity(monthKey = currentMonth, updatedAt = FormatUtils.nowIsoUtc()))
        }
    }

    suspend fun setCurrentMonth(monthKey: String) {
        val existing = dao.getSettingsOnce()
        val defaults = SharedSettings()
        dao.upsertSettings(
            AppSettingsEntity(
                id = 1,
                agencyName = existing?.agencyName ?: defaults.agencyName,
                cloudUrl = existing?.cloudUrl ?: defaults.cloudUrl,
                defaultStartTime = existing?.defaultStartTime ?: defaults.defaultStartTime,
                defaultEndTime = existing?.defaultEndTime ?: defaults.defaultEndTime,
                graceMinutes = existing?.graceMinutes ?: defaults.graceMinutes,
                currentMonth = monthKey
            )
        )
        if (dao.getMonthHeader(monthKey) == null) {
            dao.upsertMonthHeader(MonthHeaderEntity(monthKey = monthKey, updatedAt = FormatUtils.nowIsoUtc()))
        }
    }

    suspend fun updateCloudUrl(newUrl: String) {
        val existing = dao.getSettingsOnce()
        val defaults = SharedSettings()
        dao.upsertSettings(
            AppSettingsEntity(
                id = 1,
                agencyName = existing?.agencyName ?: defaults.agencyName,
                cloudUrl = newUrl.trim(),
                defaultStartTime = existing?.defaultStartTime ?: defaults.defaultStartTime,
                defaultEndTime = existing?.defaultEndTime ?: defaults.defaultEndTime,
                graceMinutes = existing?.graceMinutes ?: defaults.graceMinutes,
                currentMonth = existing?.currentMonth ?: FormatUtils.getCurrentMonthStr()
            )
        )
    }

    suspend fun updateCarriedIn(monthKey: String, carriedIn: Double) {
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(h.copy(carriedIn = carriedIn, updatedAt = FormatUtils.nowIsoUtc()))
    }

    suspend fun updateTaxes(monthKey: String, taxes: TaxesData) {
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(
            h.copy(
                ifu = taxes.ifu,
                g50 = taxes.g50,
                taxe = taxes.taxe,
                tpf = taxes.tpf,
                cnas = taxes.cnas,
                casnos = taxes.casnos,
                irg = taxes.irg,
                pvVignettes = taxes.pvVignettes,
                fines = taxes.fines,
                other = taxes.other,
                remark = taxes.remark,
                updatedAt = FormatUtils.nowIsoUtc()
            )
        )
    }

    suspend fun updateWorkerFinance(monthKey: String, workerId: String, salary: Double, advance: Double) {
        dao.upsertWorkerMonthFinance(
            WorkerMonthFinanceEntity(
                monthKey = monthKey,
                workerId = workerId,
                salary = salary,
                advance = advance
            )
        )
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(h.copy(updatedAt = FormatUtils.nowIsoUtc()))
    }

    suspend fun addWorker(name: String, role: String, initialSalary: Double, currentMonth: String): Worker {
        val existing = dao.getWorkersOnce()
        val worker = Worker(
            id = "w_${System.currentTimeMillis()}",
            name = name,
            role = role
        )
        dao.upsertWorker(
            WorkerEntity(
                id = worker.id,
                name = worker.name,
                role = worker.role,
                badge = worker.badge,
                startTime = worker.startTime,
                endTime = worker.endTime,
                sortOrder = existing.size
            )
        )
        if (initialSalary > 0.0) {
            updateWorkerFinance(currentMonth, worker.id, initialSalary, 0.0)
        }
        return worker
    }

    suspend fun addDailyIncome(
        monthKey: String,
        date: String,
        source: DailyIncomeSource,
        note: String,
        amount: Double
    ) {
        dao.insertDailyIncome(
            DailyIncomeEntity(
                id = "inc_${System.currentTimeMillis()}",
                monthKey = monthKey,
                date = date,
                source = source.wireValue,
                note = note.ifBlank { "مدخول يومي" },
                amount = amount
            )
        )
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(h.copy(updatedAt = FormatUtils.nowIsoUtc()))
    }

    suspend fun deleteDailyIncome(monthKey: String, id: String) {
        dao.deleteDailyIncomeById(id)
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(h.copy(updatedAt = FormatUtils.nowIsoUtc()))
    }

    suspend fun addManualExpense(
        monthKey: String,
        date: String,
        label: String,
        amount: Double
    ) {
        dao.insertDailyExpense(
            DailyExpenseEntity(
                id = "exp_${System.currentTimeMillis()}",
                monthKey = monthKey,
                date = date,
                label = label,
                amount = amount
            )
        )
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(h.copy(updatedAt = FormatUtils.nowIsoUtc()))
    }

    suspend fun deleteManualExpense(monthKey: String, id: String) {
        dao.deleteDailyExpenseById(id)
        val h = dao.getMonthHeader(monthKey) ?: MonthHeaderEntity(monthKey = monthKey)
        dao.upsertMonthHeader(h.copy(updatedAt = FormatUtils.nowIsoUtc()))
    }

    suspend fun transferRemainingToNextMonth(currentMonth: String, netCash: Double): String {
        val nextMonth = FormatUtils.getNextMonthStr(currentMonth)
        val nowIso = FormatUtils.nowIsoUtc()

        val curHeader = dao.getMonthHeader(currentMonth) ?: MonthHeaderEntity(monthKey = currentMonth)
        dao.upsertMonthHeader(curHeader.copy(carriedOut = netCash, updatedAt = nowIso))

        val nextHeader = dao.getMonthHeader(nextMonth) ?: MonthHeaderEntity(monthKey = nextMonth)
        dao.upsertMonthHeader(nextHeader.copy(carriedIn = netCash, updatedAt = nowIso))

        return nextMonth
    }

    suspend fun pullAndMergeFromCloud(): Result<Unit> {
        val url = dao.getSettingsOnce()?.cloudUrl?.ifBlank { SharedSettings.DEFAULT_CLOUD_SYNC_URL }
            ?: SharedSettings.DEFAULT_CLOUD_SYNC_URL
        return cloudClient.pullFromCloud(url).map { snapshot ->
            applySnapshot(snapshot, overwriteAllMonths = true)
        }
    }

    suspend fun pushAllToCloud(): Result<Boolean> {
        val settingsEntity = dao.getSettingsOnce()
        val url = settingsEntity?.cloudUrl?.ifBlank { SharedSettings.DEFAULT_CLOUD_SYNC_URL }
            ?: SharedSettings.DEFAULT_CLOUD_SYNC_URL
        val currentMonth = settingsEntity?.currentMonth ?: FormatUtils.getCurrentMonthStr()
        val (workers, months) = readFullSnapshotForExport()
        return cloudClient.pushToCloud(url, workers, currentMonth, months)
    }

    suspend fun buildExportJson(): String {
        val settingsEntity = dao.getSettingsOnce()
        val url = settingsEntity?.cloudUrl?.ifBlank { SharedSettings.DEFAULT_CLOUD_SYNC_URL }
            ?: SharedSettings.DEFAULT_CLOUD_SYNC_URL
        val currentMonth = settingsEntity?.currentMonth ?: FormatUtils.getCurrentMonthStr()
        val (workers, months) = readFullSnapshotForExport()
        return cloudClient.buildPayloadJson(workers, currentMonth, months, includeCloudUrl = url)
    }

    suspend fun importFromJson(jsonText: String): Result<Unit> = runCatching {
        val snapshot = cloudClient.parseSnapshotJson(jsonText)
        applySnapshot(snapshot, overwriteAllMonths = true)
        snapshot.currentMonth?.let { setCurrentMonth(it) }
    }

    private suspend fun applySnapshot(snapshot: CloudSnapshot, overwriteAllMonths: Boolean) {
        if (snapshot.workers.isNotEmpty()) {
            dao.clearWorkers()
            dao.upsertWorkers(snapshot.workers.mapIndexed { idx, w ->
                WorkerEntity(
                    id = w.id,
                    name = w.name,
                    role = w.role,
                    badge = w.badge,
                    startTime = w.startTime,
                    endTime = w.endTime,
                    sortOrder = idx
                )
            })
        }
        snapshot.months.forEach { (ym, cm) ->
            val localHeader = dao.getMonthHeader(ym)
            val shouldAccept = overwriteAllMonths ||
                localHeader == null ||
                (cm.updatedAt.isNotBlank() && (localHeader.updatedAt.isBlank() || cm.updatedAt > localHeader.updatedAt))
            if (shouldAccept) {
                val header = MonthHeaderEntity(
                    monthKey = ym,
                    carriedIn = cm.carriedIn,
                    carriedOut = cm.carriedOut,
                    ifu = cm.taxes.ifu,
                    g50 = cm.taxes.g50,
                    taxe = cm.taxes.taxe,
                    tpf = cm.taxes.tpf,
                    cnas = cm.taxes.cnas,
                    casnos = cm.taxes.casnos,
                    irg = cm.taxes.irg,
                    pvVignettes = cm.taxes.pvVignettes,
                    fines = cm.taxes.fines,
                    other = cm.taxes.other,
                    remark = cm.taxes.remark,
                    updatedAt = cm.updatedAt.ifBlank { FormatUtils.nowIsoUtc() }
                )
                val wfList = cm.workerFinance.map { (wId, wf) ->
                    WorkerMonthFinanceEntity(monthKey = ym, workerId = wId, salary = wf.salary, advance = wf.advance)
                }
                val incList = cm.dailyIncomes.mapIndexed { idx, inc ->
                    DailyIncomeEntity(
                        id = inc.id,
                        monthKey = ym,
                        date = inc.date,
                        source = inc.source.wireValue,
                        note = inc.note,
                        amount = inc.amount,
                        createdAt = System.currentTimeMillis() - idx
                    )
                }
                val expList = cm.manualExpenses.mapIndexed { idx, exp ->
                    DailyExpenseEntity(
                        id = exp.id,
                        monthKey = ym,
                        date = exp.date,
                        label = exp.label,
                        amount = exp.amount,
                        createdAt = System.currentTimeMillis() - idx
                    )
                }
                dao.replaceMonthData(header, wfList, incList, expList)
            }
        }
    }

    private suspend fun readFullSnapshotForExport(): Pair<List<Worker>, Map<String, MonthFinance>> {
        val workers = dao.getWorkersOnce().map {
            Worker(it.id, it.name, it.role, it.badge, it.startTime, it.endTime)
        }
        val headers = dao.getAllMonthHeadersOnce()
        val wfAll = dao.getAllWorkerMonthFinanceOnce().groupBy { it.monthKey }
        val incAll = dao.getAllDailyIncomesOnce().groupBy { it.monthKey }
        val expAll = dao.getAllDailyExpensesOnce().groupBy { it.monthKey }

        val months = headers.associate { h ->
            h.monthKey to MonthFinance(
                monthKey = h.monthKey,
                carriedIn = h.carriedIn,
                carriedOut = h.carriedOut,
                workerFinance = wfAll[h.monthKey].orEmpty().associate {
                    it.workerId to WorkerFinance(it.salary, it.advance)
                },
                taxes = TaxesData(
                    ifu = h.ifu,
                    g50 = h.g50,
                    taxe = h.taxe,
                    tpf = h.tpf,
                    cnas = h.cnas,
                    casnos = h.casnos,
                    irg = h.irg,
                    pvVignettes = h.pvVignettes,
                    fines = h.fines,
                    other = h.other,
                    remark = h.remark
                ),
                dailyIncomes = incAll[h.monthKey].orEmpty().map {
                    DailyIncomeEntry(it.id, it.date, DailyIncomeSource.fromWire(it.source), it.note, it.amount)
                },
                manualExpenses = expAll[h.monthKey].orEmpty().map {
                    DailyExpenseEntry(it.id, it.date, it.label, it.amount)
                },
                updatedAt = h.updatedAt
            )
        }
        return workers to months
    }
}

package com.example.data.remote

import com.example.data.model.DailyExpenseEntry
import com.example.data.model.DailyIncomeEntry
import com.example.data.model.DailyIncomeSource
import com.example.data.model.MonthFinance
import com.example.data.model.SharedSettings
import com.example.data.model.TaxesData
import com.example.data.model.Worker
import com.example.data.model.WorkerFinance
import com.example.utils.FormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.net.URLEncoder
import java.util.concurrent.TimeUnit

data class CloudSnapshot(
    val workers: List<Worker>,
    val currentMonth: String?,
    val months: Map<String, MonthFinance>
)

class CloudSyncClient(
    private val client: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
) {
    suspend fun pullFromCloud(baseUrl: String): Result<CloudSnapshot> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = baseUrl.trim()
            require(cleanUrl.isNotBlank()) { "رابط المزامنة فارغ" }
            val sep = if (cleanUrl.contains("?")) "&" else "?"
            val requestId = System.currentTimeMillis()
            val url = "${cleanUrl}${sep}action=read&callback=ctaAndroid_$requestId&t=$requestId"
            val request = Request.Builder()
                .url(url)
                .get()
                .build()
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    error("HTTP ${response.code}")
                }
                val rawBody = response.body?.string().orEmpty().trim()
                val jsonText = unwrapJsonpIfNeeded(rawBody)
                parseSnapshotJson(jsonText)
            }
        }
    }

    suspend fun pushToCloud(
        baseUrl: String,
        workers: List<Worker>,
        currentMonth: String,
        months: Map<String, MonthFinance>
    ): Result<Boolean> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanUrl = baseUrl.trim()
            require(cleanUrl.isNotBlank()) { "رابط المزامنة فارغ" }
            val payload = buildPayloadJson(workers, currentMonth, months)

            // Match finance_agence_94a37b0a.html: use GET save for compact payloads, POST otherwise
            if (payload.length <= 5000) {
                val sep = if (cleanUrl.contains("?")) "&" else "?"
                val encoded = URLEncoder.encode(payload, "UTF-8")
                val requestId = System.currentTimeMillis()
                val url = "${cleanUrl}${sep}action=save&payload=$encoded&callback=ctaAndroid_$requestId&t=$requestId"
                val req = Request.Builder().url(url).get().build()
                runCatching {
                    client.newCall(req).execute().use { resp ->
                        if (resp.isSuccessful) {
                            val txt = unwrapJsonpIfNeeded(resp.body?.string().orEmpty().trim())
                            val obj = runCatching { JSONObject(txt) }.getOrNull()
                            if (obj?.optString("status") == "saved") return@runCatching true
                        }
                    }
                }
            }

            val mediaType = "text/plain; charset=utf-8".toMediaType()
            val body = payload.toRequestBody(mediaType)
            val request = Request.Builder()
                .url(cleanUrl)
                .post(body)
                .build()
            client.newCall(request).execute().use { response ->
                response.isSuccessful || response.code in 200..399
            }
        }
    }

    fun buildPayloadJson(
        workers: List<Worker>,
        currentMonth: String,
        months: Map<String, MonthFinance>,
        includeCloudUrl: String? = null
    ): String {
        val nowIso = FormatUtils.nowIsoUtc()
        val workersArr = JSONArray().apply {
            workers.forEach { w ->
                put(JSONObject().apply {
                    put("id", w.id)
                    put("name", w.name)
                    put("role", w.role)
                })
            }
        }

        val monthsObj = JSONObject()
        months.forEach { (ym, m) ->
            val wfObj = JSONObject()
            m.workerFinance.forEach { (wId, wf) ->
                wfObj.put(wId, JSONObject().apply {
                    put("salary", wf.salary)
                    put("advance", wf.advance)
                })
            }

            val taxesObj = JSONObject().apply {
                put("ifu", m.taxes.ifu)
                put("g50", m.taxes.g50)
                put("taxe", m.taxes.taxe)
                put("tpf", m.taxes.tpf)
                put("cnas", m.taxes.cnas)
                put("casnos", m.taxes.casnos)
                put("irg", m.taxes.irg)
                put("pvVignettes", m.taxes.pvVignettes)
                put("fines", m.taxes.fines)
                put("other", m.taxes.other)
                put("remark", m.taxes.remark)
            }

            val incArr = JSONArray().apply {
                m.dailyIncomes.forEach { inc ->
                    put(JSONObject().apply {
                        put("id", inc.id)
                        put("date", inc.date)
                        put("source", inc.source.wireValue)
                        put("note", inc.note)
                        put("amount", inc.amount)
                    })
                }
            }

            val expArr = JSONArray().apply {
                m.manualExpenses.forEach { exp ->
                    put(JSONObject().apply {
                        put("id", exp.id)
                        put("date", exp.date)
                        put("label", exp.label)
                        put("amount", exp.amount)
                    })
                }
            }

            monthsObj.put(ym, JSONObject().apply {
                put("monthKey", ym)
                put("carriedIn", m.carriedIn)
                put("carriedOut", m.carriedOut)
                put("workerFinance", wfObj)
                put("dailyIncomes", incArr)
                put("manualExpenses", expArr)
                put("taxes", taxesObj)
                put("updatedAt", m.updatedAt.ifBlank { nowIso })
            })
        }

        val root = JSONObject().apply {
            put("version", "1.0-finance")
            put("currentMonth", currentMonth)
            if (includeCloudUrl != null) {
                put("cloudUrl", includeCloudUrl)
                put("months", monthsObj)
            }
            put("workers", workersArr)
            put("finance", JSONObject().apply {
                put("updatedAt", nowIso)
                put("months", monthsObj)
            })
        }
        return root.toString()
    }

    fun parseSnapshotJson(jsonText: String): CloudSnapshot {
        val root = JSONObject(jsonText)
        val workersList = parseWorkers(root.optJSONArray("workers"))
        val curMonth = root.optString("currentMonth").takeIf { it.matches(Regex("^\\d{4}-\\d{2}$")) }
        val monthsJson = root.optJSONObject("finance")?.optJSONObject("months")
            ?: root.optJSONObject("months")
            ?: root.optJSONObject("settings")?.optJSONObject("financeData")?.optJSONObject("months")
        return CloudSnapshot(
            workers = workersList,
            currentMonth = curMonth,
            months = parseMonths(monthsJson)
        )
    }

    private fun unwrapJsonpIfNeeded(raw: String): String {
        if (raw.startsWith("{")) return raw
        val start = raw.indexOf('(')
        val end = raw.lastIndexOf(')')
        return if (start >= 0 && end > start) {
            raw.substring(start + 1, end).trim()
        } else {
            raw
        }
    }

    private fun parseWorkers(arr: JSONArray?): List<Worker> {
        if (arr == null) return emptyList()
        val list = mutableListOf<Worker>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val id = obj.optString("id").ifBlank { continue }
            list.add(
                Worker(
                    id = id,
                    name = obj.optString("name", "عامل"),
                    role = obj.optString("role", ""),
                    badge = obj.optString("badge", ""),
                    startTime = obj.optString("startTime", "07:00"),
                    endTime = obj.optString("endTime", "17:00")
                )
            )
        }
        return list
    }

    private fun parseMonths(obj: JSONObject?): Map<String, MonthFinance> {
        if (obj == null) return emptyMap()
        val map = mutableMapOf<String, MonthFinance>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val ym = keys.next()
            val cm = obj.optJSONObject(ym) ?: continue
            val wfObj = cm.optJSONObject("workerFinance")
            val wfMap = mutableMapOf<String, WorkerFinance>()
            if (wfObj != null) {
                val wKeys = wfObj.keys()
                while (wKeys.hasNext()) {
                    val wId = wKeys.next()
                    val wVal = wfObj.optJSONObject(wId) ?: continue
                    wfMap[wId] = WorkerFinance(
                        salary = safeDouble(wVal, "salary"),
                        advance = safeDouble(wVal, "advance")
                    )
                }
            }

            val txObj = cm.optJSONObject("taxes")
            val taxes = if (txObj != null) {
                TaxesData(
                    ifu = safeDouble(txObj, "ifu"),
                    g50 = safeDouble(txObj, "g50"),
                    taxe = safeDouble(txObj, "taxe"),
                    tpf = safeDouble(txObj, "tpf"),
                    cnas = safeDouble(txObj, "cnas"),
                    casnos = safeDouble(txObj, "casnos"),
                    irg = safeDouble(txObj, "irg"),
                    pvVignettes = safeDouble(txObj, "pvVignettes"),
                    fines = safeDouble(txObj, "fines"),
                    other = safeDouble(txObj, "other"),
                    remark = txObj.optString("remark", "")
                )
            } else {
                TaxesData()
            }

            val incArr = cm.optJSONArray("dailyIncomes")
            val incomes = mutableListOf<DailyIncomeEntry>()
            if (incArr != null) {
                for (i in 0 until incArr.length()) {
                    val iObj = incArr.optJSONObject(i) ?: continue
                    val rawSrc = iObj.optString("source").ifBlank { iObj.optString("type") }
                    val rawNote = iObj.optString("note").ifBlank { iObj.optString("label", "مدخول يومي") }
                    incomes.add(
                        DailyIncomeEntry(
                            id = iObj.optString("id").ifBlank { "inc_${ym}_$i" },
                            date = iObj.optString("date", ""),
                            source = DailyIncomeSource.fromWire(rawSrc),
                            note = rawNote,
                            amount = safeDouble(iObj, "amount")
                        )
                    )
                }
            }

            val expArr = cm.optJSONArray("manualExpenses") ?: cm.optJSONArray("dailyExpenses")
            val expenses = mutableListOf<DailyExpenseEntry>()
            if (expArr != null) {
                for (i in 0 until expArr.length()) {
                    val eObj = expArr.optJSONObject(i) ?: continue
                    expenses.add(
                        DailyExpenseEntry(
                            id = eObj.optString("id").ifBlank { "exp_${ym}_$i" },
                            date = eObj.optString("date", ""),
                            label = eObj.optString("label", ""),
                            amount = safeDouble(eObj, "amount")
                        )
                    )
                }
            }

            val carriedOutVal = if (cm.has("carriedOut")) {
                safeDouble(cm, "carriedOut")
            } else {
                safeDouble(cm, "carriedOutToNextMonth")
            }

            map[ym] = MonthFinance(
                monthKey = ym,
                carriedIn = safeDouble(cm, "carriedIn"),
                carriedOut = carriedOutVal,
                workerFinance = wfMap,
                taxes = taxes,
                dailyIncomes = incomes,
                manualExpenses = expenses,
                updatedAt = cm.optString("updatedAt", "")
            )
        }
        return map
    }

    private fun safeDouble(obj: JSONObject, key: String): Double {
        val raw = obj.opt(key) ?: return 0.0
        return when (raw) {
            is Number -> raw.toDouble().takeIf { it.isFinite() } ?: 0.0
            is String -> FormatUtils.parseNum(raw)
            else -> 0.0
        }
    }
}

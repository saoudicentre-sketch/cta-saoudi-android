package com.example.utils

import android.content.Context
import android.content.Intent
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.core.content.FileProvider
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.PrintSelection
import com.example.data.model.Worker
import java.io.File
import java.nio.charset.StandardCharsets

object ExportUtils {

    fun shareJsonBackup(context: Context, monthKey: String, jsonContent: String) {
        val file = File(context.cacheDir, "CTA_finance_$monthKey.json")
        file.writeBytes(jsonContent.toByteArray(StandardCharsets.UTF_8))
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "نسخة احتياطية C.T.A. SAOUDI - $monthKey")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "تصدير النسخة الاحتياطية (JSON)"))
    }

    fun printSelectedReportA4(
        context: Context,
        monthKey: String,
        monthData: MonthFinance,
        totals: MonthTotals,
        workers: List<Worker>,
        selection: PrintSelection
    ) {
        val html = buildPrintableHtml(monthKey, monthData, totals, workers, selection)
        val webView = WebView(context)
        webView.settings.apply {
            javaScriptEnabled = true
            domStorageEnabled = true
            allowFileAccess = true
            allowContentAccess = true
            mixedContentMode = WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
        }
        webView.webViewClient = object : WebViewClient() {
            override fun onPageFinished(view: WebView?, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager ?: return
                val adapter = webView.createPrintDocumentAdapter("CTA_SAOUDI_$monthKey")
                val attributes = PrintAttributes.Builder()
                    .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                    .build()
                printManager.print("الحصيلة المالية C.T.A. SAOUDI ($monthKey)", adapter, attributes)
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
    }

    private fun esc(s: String): String = s
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")

    private fun buildPrintableHtml(
        monthKey: String,
        monthData: MonthFinance,
        totals: MonthTotals,
        workers: List<Worker>,
        selection: PrintSelection
    ): String {
        val sections = mutableListOf<String>()

        if (selection.summary) {
            sections.add(
                """
                <div class="card">
                  <h2>الملخص الشهري - C.T.A.SAOUDI (${esc(FormatUtils.formatArabicMonth(monthKey))})</h2>
                  <div class="grid2">
                    <div class="kv"><span>مداخيل الشهر</span><b dir="ltr">${FormatUtils.formatDZD(totals.monthIncome)}</b></div>
                    <div class="kv"><span>المرحل من السابق</span><b dir="ltr">${FormatUtils.formatDZD(totals.carriedIn)}</b></div>
                    <div class="kv"><span>إجمالي الرواتب</span><b dir="ltr">${FormatUtils.formatDZD(totals.totalSalaries)}</b></div>
                    <div class="kv"><span>إجمالي التسبيقات</span><b dir="ltr">${FormatUtils.formatDZD(totals.totalAdvances)}</b></div>
                    <div class="kv"><span>الضرائب والغرامات</span><b dir="ltr">${FormatUtils.formatDZD(totals.taxesOnly + totals.finesTotal)}</b></div>
                    <div class="kv"><span>المصاريف اليومية (مع التسبيقات)</span><b dir="ltr">${FormatUtils.formatDZD(totals.dailyExpensesWithAdvances)}</b></div>
                    <div class="kv"><span>الصافي المتبقي</span><b dir="ltr">${FormatUtils.formatDZD(totals.netCash)}</b></div>
                    <div class="kv"><span>المرحل للمقبل</span><b dir="ltr">${FormatUtils.formatDZD(monthData.carriedOut)}</b></div>
                  </div>
                </div>
                """.trimIndent()
            )
        }

        if (selection.charts) {
            val donutSum = totals.totalSalaries + totals.taxesOnly + totals.finesTotal + totals.dailyExpensesWithAdvances
            sections.add(
                """
                <div class="card">
                  <h2>توزيع مصاريف الشهر الحالي (الإجمالي: ${FormatUtils.formatCompact(donutSum)} DZD)</h2>
                  <table>
                    <tr><th>البند</th><th>المبلغ (DZD)</th></tr>
                    <tr><td>التسبيقات/الرواتب</td><td dir="ltr">${FormatUtils.formatDZD(totals.totalSalaries)}</td></tr>
                    <tr><td>الضرائب والاشتراكات</td><td dir="ltr">${FormatUtils.formatDZD(totals.taxesOnly)}</td></tr>
                    <tr><td>الغرامات</td><td dir="ltr">${FormatUtils.formatDZD(totals.finesTotal)}</td></tr>
                    <tr><td>المصاريف اليومية (مع التسبيقات)</td><td dir="ltr">${FormatUtils.formatDZD(totals.dailyExpensesWithAdvances)}</td></tr>
                  </table>
                </div>
                """.trimIndent()
            )
        }

        if (selection.incomes) {
            val rows = monthData.dailyIncomes.joinToString("") { x ->
                "<tr><td dir=\"ltr\">${esc(x.date)}</td><td>${esc(x.source.shortLabel)}</td><td>${esc(x.note)}</td><td dir=\"ltr\">${FormatUtils.formatDZD(x.amount)}</td></tr>"
            }.ifBlank { "<tr><td colspan=\"4\">لا توجد مداخيل مسجلة</td></tr>" }
            sections.add(
                """
                <div class="card">
                  <h2>المداخيل اليومية (${FormatUtils.formatDZD(totals.monthIncome)})</h2>
                  <table>
                    <tr><th>التاريخ</th><th>المصدر</th><th>الملاحظة</th><th>المبلغ</th></tr>
                    $rows
                  </table>
                </div>
                """.trimIndent()
            )
        }

        if (selection.salaries) {
            val rows = workers.joinToString("") { w ->
                val wf = monthData.workerFinance[w.id]
                val sal = wf?.salary ?: 0.0
                val adv = wf?.advance ?: 0.0
                "<tr><td>${esc(w.name)} (${esc(w.role)})</td><td dir=\"ltr\">${FormatUtils.formatDZD(sal)}</td><td dir=\"ltr\">${FormatUtils.formatDZD(adv)}</td><td dir=\"ltr\">${FormatUtils.formatDZD(sal - adv)}</td></tr>"
            }.ifBlank { "<tr><td colspan=\"4\">لا يوجد عمال</td></tr>" }
            sections.add(
                """
                <div class="card">
                  <h2>الرواتب والتسبيقات والمتبقي</h2>
                  <table>
                    <tr><th>العامل</th><th>الراتب</th><th>التسبيق</th><th>المتبقي</th></tr>
                    $rows
                  </table>
                </div>
                """.trimIndent()
            )
        }

        if (selection.taxes) {
            val tx = totals.taxes
            sections.add(
                """
                <div class="card">
                  <h2>الضرائب ومستحقات الدولة (${FormatUtils.formatDZD(totals.taxesOnly + totals.finesTotal)})</h2>
                  <table>
                    <tr><th>IFU</th><th>G50</th><th>Taxe</th><th>TPF</th><th>CNAS</th><th>CASNOS</th><th>IRG</th><th>PV &amp; Vignettes</th><th>الغرامات</th></tr>
                    <tr dir="ltr">
                      <td>${FormatUtils.formatCompact(tx.ifu)}</td>
                      <td>${FormatUtils.formatCompact(tx.g50)}</td>
                      <td>${FormatUtils.formatCompact(tx.taxe)}</td>
                      <td>${FormatUtils.formatCompact(tx.tpf)}</td>
                      <td>${FormatUtils.formatCompact(tx.cnas)}</td>
                      <td>${FormatUtils.formatCompact(tx.casnos)}</td>
                      <td>${FormatUtils.formatCompact(tx.irg)}</td>
                      <td>${FormatUtils.formatCompact(tx.pvVignettes)}</td>
                      <td>${FormatUtils.formatCompact(tx.fines)}</td>
                    </tr>
                  </table>
                  ${if (tx.remark.isNotBlank()) "<p><b>ملاحظة:</b> ${esc(tx.remark)}</p>" else ""}
                </div>
                """.trimIndent()
            )
        }

        if (selection.expenses) {
            val advRows = workers.mapNotNull { w ->
                val adv = monthData.workerFinance[w.id]?.advance ?: 0.0
                if (adv > 0.0) "<tr><td>-</td><td>تسبيق عامل: ${esc(w.name)}</td><td dir=\"ltr\">${FormatUtils.formatDZD(adv)}</td></tr>" else null
            }.joinToString("")
            val manRows = monthData.manualExpenses.joinToString("") { x ->
                "<tr><td dir=\"ltr\">${esc(x.date)}</td><td>${esc(x.label)}</td><td dir=\"ltr\">${FormatUtils.formatDZD(x.amount)}</td></tr>"
            }
            val body = (advRows + manRows).ifBlank { "<tr><td colspan=\"3\">لا توجد مصاريف</td></tr>" }
            sections.add(
                """
                <div class="card">
                  <h2>المصاريف اليومية شاملة التسبيقات (${FormatUtils.formatDZD(totals.dailyExpensesWithAdvances)})</h2>
                  <table>
                    <tr><th>التاريخ</th><th>البيان</th><th>المبلغ</th></tr>
                    $body
                  </table>
                </div>
                """.trimIndent()
            )
        }

        return """
        <!DOCTYPE html>
        <html lang="ar" dir="rtl">
        <head>
          <meta charset="UTF-8" />
          <style>
            @page { size: A4 portrait; margin: 12mm; }
            body { font-family: sans-serif; color: #0f172a; margin: 0; font-size: 10.5pt; }
            .header { text-align: center; border-bottom: 2px solid #0f172a; padding-bottom: 8px; margin-bottom: 12px; }
            .card { border: 1px solid #334155; border-radius: 8px; padding: 10px 12px; margin-bottom: 12px; page-break-inside: avoid; }
            h1 { margin: 0; font-size: 14pt; }
            h2 { margin: 0 0 8px 0; font-size: 11.5pt; }
            table { width: 100%; border-collapse: collapse; font-size: 9.5pt; }
            th, td { border: 1px solid #475569; padding: 5px 7px; text-align: right; }
            th { background: #f1f5f9; }
            .grid2 { display: table; width: 100%; border-spacing: 6px; }
            .kv { display: inline-block; width: 47%; border: 1px solid #cbd5e1; border-radius: 6px; padding: 5px 8px; margin: 2px 1%; box-sizing: border-box; font-size: 9.5pt; }
            .kv b { float: left; font-family: monospace; }
          </style>
        </head>
        <body>
          <div class="header">
            <h1>C.T.A. SAOUDI - وكالة المراقبة التقنية للسيارات (بن مهيدي، الطارف)</h1>
            <p style="margin:4px 0 0 0;">الشهر المالي: <strong dir="ltr">${esc(monthKey)}</strong> (${esc(FormatUtils.formatArabicMonth(monthKey))})</p>
          </div>
          ${sections.joinToString("\n")}
        </body>
        </html>
        """.trimIndent()
    }
}

package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyExpenseEntry
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.Worker
import com.example.ui.components.AppCard
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber700
import com.example.ui.theme.Amber950
import com.example.ui.theme.Blue500
import com.example.ui.theme.Blue600
import com.example.ui.theme.Blue700
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.Emerald700
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg2
import com.example.ui.theme.Red400
import com.example.ui.theme.Red700
import com.example.ui.theme.Rose300
import com.example.ui.theme.Sky300
import com.example.ui.theme.Sky400
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.ExportUtils
import com.example.utils.FormatUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DailyExpensesTab(
    selectedFullDate: String,
    currentMonth: String,
    monthData: MonthFinance,
    workers: List<Worker>,
    totals: MonthTotals,
    cloudUrl: String,
    onAddExpense: (date: String, label: String, amount: Double) -> Unit,
    onDeleteExpense: (String) -> Unit,
    onSaveCloudUrl: (String) -> Unit,
    onPullCloud: () -> Unit,
    onPushCloud: () -> Unit,
    onSyncNow: () -> Unit,
    onExportJsonProvider: suspend () -> String,
    onImportJson: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var dateText by remember { mutableStateOf(selectedFullDate) }
    var labelText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var urlText by remember(cloudUrl) { mutableStateOf(cloudUrl) }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedFullDate) {
        dateText = selectedFullDate
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
            }.getOrNull()?.let(onImportJson)
        }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            initialDate = dateText,
            onDateSelected = { picked ->
                dateText = picked
                showDatePicker = false
            },
            onDismiss = { showDatePicker = false }
        )
    }

    val advanceRows = workers.mapNotNull { w ->
        val adv = monthData.workerFinance[w.id]?.advance ?: 0.0
        if (adv > 0.0) w to adv else null
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Daily expenses + advances card
        item {
            AppCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "المصاريف اليومية (شاملة التسبيقات)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Sky300,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Amber950.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, Amber700.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = FormatUtils.formatDZD(totals.dailyExpensesWithAdvances),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Amber300,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = BorderLine)

                    Surface(
                        onClick = { showDatePicker = true },
                        shape = RoundedCornerShape(12.dp),
                        color = InputBg,
                        border = BorderStroke(1.dp, BorderInput),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("التاريخ:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = dateText,
                                    fontFamily = JetBrainsMonoFontFamily,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "اختيار التاريخ", tint = Sky400)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = labelText,
                        onValueChange = { labelText = it },
                        placeholder = { Text("بيان المصروف") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Blue500,
                            unfocusedBorderColor = BorderInput,
                            focusedContainerColor = InputBg,
                            unfocusedContainerColor = InputBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daily_expense_label_input")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = amountText,
                            onValueChange = { amountText = FormatUtils.sanitizeDecimalInput(it) },
                            placeholder = { Text("المبلغ", fontFamily = JetBrainsMonoFontFamily) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Blue500,
                                unfocusedBorderColor = BorderInput,
                                focusedContainerColor = InputBg,
                                unfocusedContainerColor = InputBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("daily_expense_amount_input")
                        )
                        Button(
                            onClick = {
                                val amt = FormatUtils.parseNum(amountText)
                                if (labelText.isNotBlank() && amt > 0.0) {
                                    onAddExpense(dateText, labelText, amt)
                                    labelText = ""
                                    amountText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Red700, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("add_daily_expense_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "إضافة")
                        }
                    }

                    if (advanceRows.isEmpty() && monthData.manualExpenses.isEmpty()) {
                        Text(
                            text = "لا توجد مصاريف.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }
        }

        // Automatic worker advance rows (matching HTML!)
        items(advanceRows, key = { "adv_${it.first.id}" }) { (worker, adv) ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Amber950.copy(alpha = 0.28f),
                border = BorderStroke(1.dp, Amber700.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "تسبيق عامل: ${worker.name}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Amber200
                    )
                    Text(
                        text = FormatUtils.formatDZD(adv),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = Amber300
                    )
                }
            }
        }

        // Manual expenses
        items(monthData.manualExpenses, key = { it.id }) { item ->
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = InputBg,
                border = BorderStroke(1.dp, BorderLine),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = item.date,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 11.sp,
                            color = TextMuted
                        )
                        Text(text = item.label, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(
                            text = FormatUtils.formatDZD(item.amount),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Rose300
                        )
                    }
                    IconButton(onClick = { onDeleteExpense(item.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(id = R.string.delete), tint = Red400)
                    }
                }
            }
        }

        // Cloud Sync & JSON Backup Settings card
        item {
            AppCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = Sky400)
                            Text(
                                text = "إعدادات الربط والمزامنة السحابية",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                        }
                        Text(
                            text = "Google Apps Script",
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 10.sp,
                            color = TextMuted
                        )
                    }
                    HorizontalDivider(color = BorderLine)

                    Text(
                        text = "رابط سكريبت Google Apps Script (/exec)",
                        style = MaterialTheme.typography.labelMedium,
                        color = TextSecondary
                    )
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                        OutlinedTextField(
                            value = urlText,
                            onValueChange = { urlText = it },
                            placeholder = { Text("https://script.google.com/macros/s/.../exec", fontSize = 11.sp) },
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = JetBrainsMonoFontFamily,
                                color = Sky300
                            ),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Blue500,
                                unfocusedBorderColor = BorderInput,
                                focusedContainerColor = InputBg,
                                unfocusedContainerColor = InputBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("cloud_url_input")
                        )
                    }

                    Button(
                        onClick = { onSaveCloudUrl(urlText) },
                        colors = ButtonDefaults.buttonColors(containerColor = Blue600, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("save_cloud_url_button")
                    ) {
                        Text("حفظ الرابط", style = MaterialTheme.typography.labelLarge)
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActionPillButton("سحب من السحابة", PanelBg2, Sky300, onPullCloud)
                        ActionPillButton("رفع إلى السحابة", Emerald700, Color.White, onPushCloud)
                        ActionPillButton("مزامنة الآن", Blue700, Color.White, onSyncNow)
                        ActionPillButton("تصدير JSON", Amber600, Color.White) {
                            scope.launch {
                                val json = onExportJsonProvider()
                                ExportUtils.shareJsonBackup(context, currentMonth, json)
                            }
                        }
                        ActionPillButton("استيراد JSON", PanelBg2, TextSecondary) {
                            importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActionPillButton(
    text: String,
    bg: Color,
    fg: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.dp, BorderLine),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = text, style = MaterialTheme.typography.labelMedium, color = fg)
        }
    }
}

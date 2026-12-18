package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.PrintSelection
import com.example.ui.theme.Blue300
import com.example.ui.theme.Blue500
import com.example.ui.theme.Blue600
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.PanelBg2
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun AddWorkerDialog(
    onConfirm: (name: String, role: String, salary: Double) -> Unit,
    onDismiss: () -> Unit
) {
    var name by remember { mutableStateOf("") }
    var role by remember { mutableStateOf("مراقب تقني") }
    var salary by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelBg,
        titleContentColor = TextPrimary,
        textContentColor = TextSecondary,
        title = { Text("إضافة عامل جديد", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم العامل *") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Blue500,
                        unfocusedBorderColor = BorderInput,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = role,
                    onValueChange = { role = it },
                    label = { Text("المنصب *") },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Blue500,
                        unfocusedBorderColor = BorderInput,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = salary,
                    onValueChange = { salary = FormatUtils.sanitizeDecimalInput(it) },
                    label = { Text("الراتب الشهري (اختياري)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Blue500,
                        unfocusedBorderColor = BorderInput,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(name, role.ifBlank { "عامل" }, FormatUtils.parseNum(salary))
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = Blue600, contentColor = Color.White)
            ) {
                Text("حفظ العامل")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel), color = TextSecondary)
            }
        }
    )
}

@Composable
fun PrintSelectorDialog(
    selection: PrintSelection,
    onSelectionChange: (PrintSelection) -> Unit,
    onConfirmPrint: (PrintSelection) -> Unit,
    onDismiss: () -> Unit
) {
    val items = listOf(
        Triple("الملخص الشهري والصافي والمرحل", selection.summary) { v: Boolean -> onSelectionChange(selection.copy(summary = v)) },
        Triple("المنحنيات البيانية وتوزيع المصاريف", selection.charts) { v: Boolean -> onSelectionChange(selection.copy(charts = v)) },
        Triple("المداخيل اليومية (Caisse / Plastifieuse)", selection.incomes) { v: Boolean -> onSelectionChange(selection.copy(incomes = v)) },
        Triple("الرواتب والتسبيقات والمتبقي", selection.salaries) { v: Boolean -> onSelectionChange(selection.copy(salaries = v)) },
        Triple("الضرائب ومستحقات الدولة", selection.taxes) { v: Boolean -> onSelectionChange(selection.copy(taxes = v)) },
        Triple("المصاريف اليومية", selection.expenses) { v: Boolean -> onSelectionChange(selection.copy(expenses = v)) }
    )

    val anySelected = selection.summary || selection.charts || selection.incomes ||
        selection.salaries || selection.taxes || selection.expenses

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelBg,
        titleContentColor = TextPrimary,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, tint = Blue300)
                Text("اختر ما تريد طباعته", style = MaterialTheme.typography.titleMedium)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.forEach { (label, checked, setter) ->
                    Surface(
                        onClick = { setter(!checked) },
                        shape = RoundedCornerShape(12.dp),
                        color = InputBg,
                        border = BorderStroke(1.dp, if (checked) Blue500.copy(alpha = 0.65f) else BorderLine),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                color = TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Checkbox(
                                checked = checked,
                                onCheckedChange = setter,
                                colors = CheckboxDefaults.colors(
                                    checkedColor = Blue600,
                                    uncheckedColor = TextSecondary
                                )
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        onClick = {
                            onSelectionChange(PrintSelection(true, true, true, true, true, true))
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = PanelBg2,
                        border = BorderStroke(1.dp, BorderLine),
                        modifier = Modifier.height(48.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("تحديد الكل", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                        }
                    }
                    Button(
                        onClick = { onConfirmPrint(selection) },
                        enabled = anySelected,
                        colors = ButtonDefaults.buttonColors(containerColor = Blue600, contentColor = Color.White),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("confirm_print_selected_button")
                    ) {
                        Icon(Icons.Rounded.Print, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("طباعة المحدد", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.close), color = TextSecondary)
            }
        }
    )
}

@Composable
fun CustomChartRangeDialog(
    fromMonth: String,
    toMonth: String,
    onApply: (from: String, to: String) -> Unit,
    onDismiss: () -> Unit
) {
    var fromText by remember(fromMonth) { mutableStateOf(fromMonth) }
    var toText by remember(toMonth) { mutableStateOf(toMonth) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelBg,
        titleContentColor = TextPrimary,
        title = { Text("تحديد فترة المنحنى (YYYY-MM)", style = MaterialTheme.typography.titleMedium) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = fromText,
                    onValueChange = { fromText = it.trim() },
                    label = { Text("من شهر") },
                    placeholder = { Text("2026-01", fontFamily = JetBrainsMonoFontFamily) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Blue500,
                        unfocusedBorderColor = BorderInput,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = toText,
                    onValueChange = { toText = it.trim() },
                    label = { Text("إلى شهر") },
                    placeholder = { Text("2026-12", fontFamily = JetBrainsMonoFontFamily) },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Blue500,
                        unfocusedBorderColor = BorderInput,
                        focusedContainerColor = InputBg,
                        unfocusedContainerColor = InputBg
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onApply(fromText, toText)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = Blue600, contentColor = Color.White)
            ) {
                Text("تطبيق")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel), color = TextSecondary)
            }
        }
    )
}

@Composable
fun MonthPickerDialog(
    currentMonth: String,
    onSelectMonth: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val parts = currentMonth.split("-")
    var selectedYear by remember(currentMonth) {
        mutableIntStateOf(parts.getOrNull(0)?.toIntOrNull() ?: 2026)
    }
    val currentMonthNum = parts.getOrNull(1)?.toIntOrNull() ?: 1

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = PanelBg,
        titleContentColor = TextPrimary,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { selectedYear -= 1 }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "السنة السابقة", tint = TextPrimary)
                }
                Text(
                    text = selectedYear.toString(),
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold
                )
                IconButton(onClick = { selectedYear += 1 }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "السنة القادمة", tint = TextPrimary)
                }
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FormatUtils.ARABIC_MONTH_NAMES.chunked(3).forEachIndexed { rowIdx, rowItems ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowItems.forEachIndexed { colIdx, label ->
                            val monthNum = rowIdx * 3 + colIdx + 1
                            val ym = String.format(Locale.US, "%04d-%02d", selectedYear, monthNum)
                            val isSelected = selectedYear == parts.getOrNull(0)?.toIntOrNull() && monthNum == currentMonthNum
                            Surface(
                                onClick = {
                                    onSelectMonth(ym)
                                    onDismiss()
                                },
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSelected) Blue600 else PanelBg2,
                                border = BorderStroke(1.dp, if (isSelected) Blue500 else BorderLine),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(4.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.close), color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerDialog(
    initialDate: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val initialMillis = remember(initialDate) {
        try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            sdf.timeZone = TimeZone.getTimeZone("UTC")
            sdf.parse(initialDate)?.time
        } catch (_: Throwable) {
            null
        }
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)

    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = datePickerState.selectedDateMillis
                    if (millis != null) {
                        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                        sdf.timeZone = TimeZone.getTimeZone("UTC")
                        onDateSelected(sdf.format(Date(millis)))
                    } else {
                        onDismiss()
                    }
                }
            ) {
                Text("تأكيد", color = Blue500)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(id = R.string.cancel), color = TextSecondary)
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonthFinance
import com.example.data.model.Worker
import com.example.data.model.WorkerFinance
import com.example.ui.components.AppCard
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Blue500
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald700
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.utils.FormatUtils
import kotlin.math.abs

@Composable
fun SalariesTab(
    currentMonth: String,
    workers: List<Worker>,
    monthData: MonthFinance,
    onUpdateWorkerFinance: (workerId: String, salary: Double, advance: Double) -> Unit,
    onOpenAddWorker: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("الرواتب والتسبيقات", style = MaterialTheme.typography.titleMedium, color = Amber300)
                            Text(
                                text = "التسبيقات تُحسب ضمن المصاريف وتُخصم من راتب العامل دون تكرار.",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Button(
                            onClick = onOpenAddWorker,
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald700, contentColor = Color.White),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("add_worker_button")
                        ) {
                            Text("+ عامل", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    HorizontalDivider(color = BorderLine)
                }
            }
        }

        items(workers, key = { it.id }) { worker ->
            val wf = monthData.workerFinance[worker.id] ?: WorkerFinance()
            WorkerFinanceRowCard(
                currentMonth = currentMonth,
                worker = worker,
                workerFinance = wf,
                onUpdate = { sal, adv -> onUpdateWorkerFinance(worker.id, sal, adv) }
            )
        }
    }
}

@Composable
private fun WorkerFinanceRowCard(
    currentMonth: String,
    worker: Worker,
    workerFinance: WorkerFinance,
    onUpdate: (salary: Double, advance: Double) -> Unit
) {
    var salaryText by remember(currentMonth, worker.id) {
        mutableStateOf(FormatUtils.formatEditableNumber(workerFinance.salary))
    }
    var advanceText by remember(currentMonth, worker.id) {
        mutableStateOf(FormatUtils.formatEditableNumber(workerFinance.advance))
    }

    LaunchedEffect(workerFinance.salary, currentMonth) {
        if (abs(FormatUtils.parseNum(salaryText) - workerFinance.salary) > 0.001) {
            salaryText = FormatUtils.formatEditableNumber(workerFinance.salary)
        }
    }
    LaunchedEffect(workerFinance.advance, currentMonth) {
        if (abs(FormatUtils.parseNum(advanceText) - workerFinance.advance) > 0.001) {
            advanceText = FormatUtils.formatEditableNumber(workerFinance.advance)
        }
    }

    val salVal = FormatUtils.parseNum(salaryText)
    val advVal = FormatUtils.parseNum(advanceText)
    val remaining = salVal - advVal

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = InputBg,
        border = BorderStroke(1.dp, BorderLine),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(worker.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text(worker.role, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                }
                Text(
                    text = "متبقي: ${FormatUtils.formatDZD(remaining)}",
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (remaining >= 0) Emerald400 else Red400
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("الراتب", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                    OutlinedTextField(
                        value = salaryText,
                        onValueChange = { raw ->
                            val clean = FormatUtils.sanitizeDecimalInput(raw)
                            salaryText = clean
                            onUpdate(FormatUtils.parseNum(clean), advVal)
                        },
                        placeholder = { Text("0", fontFamily = JetBrainsMonoFontFamily) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = TextPrimary
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Blue500,
                            unfocusedBorderColor = BorderInput,
                            focusedContainerColor = Color(0xFF090B10),
                            unfocusedContainerColor = Color(0xFF090B10)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("التسبيق الممنوح", style = MaterialTheme.typography.labelSmall, color = Amber300)
                    OutlinedTextField(
                        value = advanceText,
                        onValueChange = { raw ->
                            val clean = FormatUtils.sanitizeDecimalInput(raw)
                            advanceText = clean
                            onUpdate(salVal, FormatUtils.parseNum(clean))
                        },
                        placeholder = { Text("0", fontFamily = JetBrainsMonoFontFamily) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = JetBrainsMonoFontFamily,
                            color = Amber300
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Amber400,
                            unfocusedBorderColor = BorderInput,
                            focusedContainerColor = Color(0xFF090B10),
                            unfocusedContainerColor = Color(0xFF090B10)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}

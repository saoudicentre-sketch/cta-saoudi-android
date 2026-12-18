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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DailyIncomeEntry
import com.example.data.model.DailyIncomeSource
import com.example.data.model.MonthTotals
import com.example.ui.components.AppCard
import com.example.ui.components.AppDatePickerDialog
import com.example.ui.theme.Blue300
import com.example.ui.theme.Blue950
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald500
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald700
import com.example.ui.theme.Emerald950
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red400
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils

@Composable
fun DailyIncomeTab(
    selectedFullDate: String,
    incomes: List<DailyIncomeEntry>,
    totals: MonthTotals,
    onAddIncome: (date: String, source: DailyIncomeSource, note: String, amount: Double) -> Unit,
    onDeleteIncome: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var dateText by remember { mutableStateOf(selectedFullDate) }
    var selectedSource by remember { mutableStateOf(DailyIncomeSource.CAISSE) }
    var noteText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var showDatePicker by remember { mutableStateOf(false) }

    LaunchedEffect(selectedFullDate) {
        dateText = selectedFullDate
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

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppCard {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "المداخيل اليومية (Caisse / Plastifieuse)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Emerald400,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Emerald950.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, Emerald700.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = FormatUtils.formatDZD(totals.monthIncome),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Emerald400,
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
                                Icon(Icons.Rounded.CalendarMonth, contentDescription = "اختيار التاريخ", tint = Emerald400)
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DailyIncomeSource.entries.forEach { src ->
                            val selected = selectedSource == src
                            FilterChip(
                                selected = selected,
                                onClick = { selectedSource = src },
                                label = {
                                    Text(
                                        text = src.labelAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (src == DailyIncomeSource.CAISSE) {
                                        Emerald950
                                    } else {
                                        Blue950
                                    },
                                    selectedLabelColor = if (src == DailyIncomeSource.CAISSE) Emerald400 else Blue300
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                            )
                        }
                    }

                    OutlinedTextField(
                        value = noteText,
                        onValueChange = { noteText = it },
                        placeholder = { Text("ملاحظة") },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Emerald500,
                            unfocusedBorderColor = BorderInput,
                            focusedContainerColor = InputBg,
                            unfocusedContainerColor = InputBg
                        ),
                        modifier = Modifier.fillMaxWidth()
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
                                focusedBorderColor = Emerald500,
                                unfocusedBorderColor = BorderInput,
                                focusedContainerColor = InputBg,
                                unfocusedContainerColor = InputBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("daily_income_amount_input")
                        )
                        Button(
                            onClick = {
                                val amt = FormatUtils.parseNum(amountText)
                                if (amt > 0.0) {
                                    onAddIncome(dateText, selectedSource, noteText, amt)
                                    noteText = ""
                                    amountText = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Emerald600, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("add_daily_income_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = "إضافة")
                        }
                    }

                    if (incomes.isEmpty()) {
                        Text(
                            text = "لا توجد مداخيل مسجلة.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }

        items(incomes, key = { it.id }) { item ->
            val isCaisse = item.source == DailyIncomeSource.CAISSE
            Surface(
                shape = RoundedCornerShape(14.dp),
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
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = item.date,
                                fontFamily = JetBrainsMonoFontFamily,
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = if (isCaisse) Emerald950 else Blue950
                            ) {
                                Text(
                                    text = item.source.shortLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (isCaisse) Emerald400 else Blue300,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(text = item.note, style = MaterialTheme.typography.bodyMedium, color = Color.White)
                        Text(
                            text = FormatUtils.formatDZD(item.amount),
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Emerald400
                        )
                    }
                    IconButton(onClick = { onDeleteIncome(item.id) }) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(id = R.string.delete), tint = Red400)
                    }
                }
            }
        }
    }
}

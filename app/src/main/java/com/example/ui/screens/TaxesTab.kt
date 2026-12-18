package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MonthTotals
import com.example.data.model.TaxesData
import com.example.ui.components.AppCard
import com.example.ui.theme.Blue500
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.Red300
import com.example.ui.theme.Red400
import com.example.ui.theme.Red800
import com.example.ui.theme.Red950
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils
import kotlin.math.abs

@Composable
fun TaxesTab(
    currentMonth: String,
    taxes: TaxesData,
    totals: MonthTotals,
    onTaxesChange: (TaxesData) -> Unit,
    modifier: Modifier = Modifier
) {
    var remarkText by remember(currentMonth) { mutableStateOf(taxes.remark) }
    LaunchedEffect(taxes.remark, currentMonth) {
        if (remarkText != taxes.remark) remarkText = taxes.remark
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            AppCard {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "الضرائب ومستحقات الدولة (DZD)",
                            style = MaterialTheme.typography.titleMedium,
                            color = Red400,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Red950.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, Red800.copy(alpha = 0.6f))
                        ) {
                            Text(
                                text = FormatUtils.formatDZD(totals.taxesOnly + totals.finesTotal),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                                color = Red300,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }

                    HorizontalDivider(color = BorderLine)

                    val fields = listOf(
                        Triple("IFU", taxes.ifu) { v: Double -> onTaxesChange(taxes.copy(ifu = v)) },
                        Triple("G50", taxes.g50) { v: Double -> onTaxesChange(taxes.copy(g50 = v)) },
                        Triple("Taxe", taxes.taxe) { v: Double -> onTaxesChange(taxes.copy(taxe = v)) },
                        Triple("TPF", taxes.tpf) { v: Double -> onTaxesChange(taxes.copy(tpf = v)) },
                        Triple("CNAS", taxes.cnas) { v: Double -> onTaxesChange(taxes.copy(cnas = v)) },
                        Triple("CASNOS", taxes.casnos) { v: Double -> onTaxesChange(taxes.copy(casnos = v)) },
                        Triple("IRG", taxes.irg) { v: Double -> onTaxesChange(taxes.copy(irg = v)) },
                        Triple("PV & Vignettes", taxes.pvVignettes) { v: Double -> onTaxesChange(taxes.copy(pvVignettes = v)) },
                        Triple("الغرامات", taxes.fines) { v: Double -> onTaxesChange(taxes.copy(fines = v)) }
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        fields.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                pair.forEach { (label, value, setter) ->
                                    TaxGridCell(
                                        currentMonth = currentMonth,
                                        label = label,
                                        value = value,
                                        onValueChange = setter,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    androidx.compose.foundation.layout.Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "ملاحظة (Remarque - Autre)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextSecondary
                        )
                        OutlinedTextField(
                            value = remarkText,
                            onValueChange = { raw ->
                                remarkText = raw
                                onTaxesChange(taxes.copy(remark = raw))
                            },
                            placeholder = { Text("تفاصيل الغرامة أو المستحق الآخر...") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Blue500,
                                unfocusedBorderColor = BorderInput,
                                focusedContainerColor = InputBg,
                                unfocusedContainerColor = InputBg
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TaxGridCell(
    currentMonth: String,
    label: String,
    value: Double,
    onValueChange: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var text by remember(currentMonth, label) {
        mutableStateOf(FormatUtils.formatEditableNumber(value))
    }
    LaunchedEffect(value, currentMonth) {
        if (abs(FormatUtils.parseNum(text) - value) > 0.001) {
            text = FormatUtils.formatEditableNumber(value)
        }
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = InputBg,
        border = BorderStroke(1.dp, BorderLine)
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = TextSecondary
            )
            OutlinedTextField(
                value = text,
                onValueChange = { raw ->
                    val clean = FormatUtils.sanitizeDecimalInput(raw)
                    text = clean
                    onValueChange(FormatUtils.parseNum(clean))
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
    }
}

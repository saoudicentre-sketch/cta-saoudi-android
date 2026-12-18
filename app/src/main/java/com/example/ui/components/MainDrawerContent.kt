package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MainTab
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.ui.theme.Amber200
import com.example.ui.theme.Amber300
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber600
import com.example.ui.theme.Amber950
import com.example.ui.theme.Blue200
import com.example.ui.theme.Blue300
import com.example.ui.theme.Blue400
import com.example.ui.theme.Blue500
import com.example.ui.theme.Blue600
import com.example.ui.theme.Blue950
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.DrawerBg
import com.example.ui.theme.Emerald400
import com.example.ui.theme.Emerald600
import com.example.ui.theme.Emerald950
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.PanelBg2
import com.example.ui.theme.Red400
import com.example.ui.theme.Rose200
import com.example.ui.theme.Rose400
import com.example.ui.theme.Rose700
import com.example.ui.theme.Rose950
import com.example.ui.theme.Sky300
import com.example.ui.theme.Sky400
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.utils.FormatUtils
import kotlin.math.abs

@Composable
fun MainDrawerContent(
    currentMonth: String,
    monthData: MonthFinance,
    totals: MonthTotals,
    selectedTab: MainTab,
    onSelectTab: (MainTab) -> Unit,
    onCarriedInChange: (Double) -> Unit,
    onTransferNextMonth: () -> Unit,
    onCloseDrawer: () -> Unit
) {
    val nextMonth = FormatUtils.getNextMonthStr(currentMonth)
    var carriedInText by remember(currentMonth) {
        mutableStateOf(FormatUtils.formatEditableNumber(monthData.carriedIn))
    }

    LaunchedEffect(monthData.carriedIn, currentMonth) {
        val parsed = FormatUtils.parseNum(carriedInText)
        if (abs(parsed - monthData.carriedIn) > 0.001) {
            carriedInText = FormatUtils.formatEditableNumber(monthData.carriedIn)
        }
    }

    ModalDrawerSheet(
        drawerContainerColor = DrawerBg,
        drawerContentColor = TextPrimary,
        modifier = Modifier
            .fillMaxHeight()
            .width(340.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxHeight()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Rounded.List, contentDescription = null, tint = Blue400)
                    Text(
                        text = "قائمة رئيسية",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White
                    )
                }
                IconButton(onClick = onCloseDrawer) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(id = R.string.close), tint = TextMuted)
                }
            }
            HorizontalDivider(color = BorderLine)

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Navigation Shortcuts
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerShortcutBtn(
                        title = "المنحنيات البيانية",
                        icon = Icons.Rounded.ShowChart,
                        iconTint = Blue300,
                        selected = selectedTab == MainTab.CHARTS,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.CHARTS); onCloseDrawer() }
                    )
                    DrawerShortcutBtn(
                        title = "المداخيل اليومية",
                        icon = Icons.Rounded.Payments,
                        iconTint = Emerald400,
                        selected = selectedTab == MainTab.INCOMES,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.INCOMES); onCloseDrawer() }
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DrawerShortcutBtn(
                        title = "الرواتب والتسبيقات",
                        icon = Icons.Rounded.Groups,
                        iconTint = Amber400,
                        selected = selectedTab == MainTab.SALARIES,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.SALARIES); onCloseDrawer() }
                    )
                    DrawerShortcutBtn(
                        title = "الضرائب والغرامات",
                        icon = Icons.Rounded.AccountBalance,
                        iconTint = Red400,
                        selected = selectedTab == MainTab.TAXES,
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(MainTab.TAXES); onCloseDrawer() }
                    )
                }
                DrawerShortcutBtn(
                    title = "المصاريف اليومية والإعدادات",
                    icon = Icons.Rounded.ReceiptLong,
                    iconTint = Sky400,
                    selected = selectedTab == MainTab.EXPENSES,
                    modifier = Modifier.fillMaxWidth(),
                    onClick = { onSelectTab(MainTab.EXPENSES); onCloseDrawer() }
                )

                // Colored KPI Cards matching finance_agence_94a37b0a.html
                DrawerColoredCard(
                    bg = Emerald950.copy(alpha = 0.45f),
                    border = Emerald600.copy(alpha = 0.55f),
                    title = "إجمالي المتاح (المداخيل + المرحل + آلة التغليف)",
                    titleColor = Emerald400.copy(alpha = 0.85f),
                    value = FormatUtils.formatDZD(totals.totalAvailable),
                    valueColor = Emerald400,
                    subLines = listOf(
                        "مداخيل الشهر: ${FormatUtils.formatCompact(totals.monthIncome)} DZD | مرحل: ${FormatUtils.formatCompact(totals.carriedIn)} DZD",
                        "مداخيل الفحص: ${FormatUtils.formatCompact(totals.caisseTotal)} DZD | آلة التغليف: ${FormatUtils.formatCompact(totals.plastTotal)} DZD"
                    )
                )

                DrawerColoredCard(
                    bg = Amber950.copy(alpha = 0.40f),
                    border = Amber600.copy(alpha = 0.55f),
                    title = "إجمالي الرواتب والتسبيقات",
                    titleColor = Amber200.copy(alpha = 0.85f),
                    value = FormatUtils.formatDZD(totals.totalSalaries),
                    valueColor = Amber300,
                    subLines = listOf(
                        "تسبيقات: ${FormatUtils.formatCompact(totals.totalAdvances)} DZD | متبقي للعمال: ${FormatUtils.formatCompact(totals.remainingForWorkers)} DZD"
                    )
                )

                DrawerColoredCard(
                    bg = Rose950.copy(alpha = 0.45f),
                    border = Rose700.copy(alpha = 0.55f),
                    title = "الضرائب والغرامات والمصاريف اليومية",
                    titleColor = Rose200.copy(alpha = 0.85f),
                    value = FormatUtils.formatDZD(totals.totalOutflows),
                    valueColor = Rose400,
                    subLines = listOf(
                        "ضرائب وغرامات: ${FormatUtils.formatCompact(totals.taxesOnly + totals.finesTotal)} DZD | يومية: ${FormatUtils.formatCompact(totals.dailyExpensesWithAdvances)} DZD"
                    )
                )

                DrawerColoredCard(
                    bg = Blue950.copy(alpha = 0.45f),
                    border = Blue600.copy(alpha = 0.6f),
                    title = "الصافي المتبقي في الصندوق",
                    titleColor = Blue200.copy(alpha = 0.85f),
                    value = FormatUtils.formatDZD(abs(totals.netCash)) + if (totals.netCash < 0) "-" else "",
                    valueColor = Color.White,
                    subLines = listOf(
                        if (totals.netCash < 0) "عجز مالي في الشهر المحدد" else "فائض / رصيد إيجابي"
                    ),
                    subColor = Blue300
                )

                // Month income + Carried In + Transfer button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PanelBg,
                    border = BorderStroke(1.dp, BorderLine),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "مداخيل الشهر (مجموع المداخيل اليومية) (DZD)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Emerald400
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = InputBg,
                            border = BorderStroke(1.dp, BorderInput),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = FormatUtils.formatDZD(totals.monthIncome),
                                fontFamily = JetBrainsMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                                color = Emerald400,
                                textAlign = TextAlign.End,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp)
                            )
                        }

                        Text(
                            text = "المبلغ المرحل من الشهر السابق (DZD)",
                            style = MaterialTheme.typography.labelMedium,
                            color = Sky300
                        )
                        OutlinedTextField(
                            value = carriedInText,
                            onValueChange = { raw ->
                                val clean = FormatUtils.sanitizeDecimalInput(raw)
                                carriedInText = clean
                                onCarriedInChange(FormatUtils.parseNum(clean))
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
                                focusedContainerColor = InputBg,
                                unfocusedContainerColor = InputBg
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("carried_in_input")
                        )

                        Button(
                            onClick = onTransferNextMonth,
                            colors = ButtonDefaults.buttonColors(containerColor = Blue600, contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("carry_over_button")
                        ) {
                            Text(
                                text = "ترحيل الصافي المتبقي إلى $nextMonth",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = null, modifier = Modifier.size(18.dp))
                        }
                    }
                }

                // 10-item breakdown grid
                Text(
                    text = "تفصيل الضرائب والمصاريف للشهر الحالي:",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                val breakdown = listOf(
                    "IFU" to totals.taxes.ifu,
                    "G50" to totals.taxes.g50,
                    "Taxe" to totals.taxes.taxe,
                    "TPF" to totals.taxes.tpf,
                    "CNAS" to totals.taxes.cnas,
                    "CASNOS" to totals.taxes.casnos,
                    "IRG" to totals.taxes.irg,
                    "PV & Vignettes" to totals.taxes.pvVignettes,
                    "الغرامات" to totals.taxes.fines,
                    "مصاريف يومية" to totals.dailyExpensesWithAdvances
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    breakdown.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            pair.forEach { (label, value) ->
                                Row(
                                    modifier = Modifier
                                        .weight(1f)
                                        .background(PanelBg2, RoundedCornerShape(10.dp))
                                        .border(1.dp, BorderLine, RoundedCornerShape(10.dp))
                                        .padding(horizontal = 8.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = TextMuted
                                    )
                                    Text(
                                        text = FormatUtils.formatCompact(value),
                                        fontFamily = JetBrainsMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DrawerShortcutBtn(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) Blue600.copy(alpha = 0.25f) else PanelBg2,
        border = BorderStroke(1.dp, if (selected) Blue500 else BorderLine),
        modifier = modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = if (selected) Color.White else TextSecondary,
                maxLines = 1
            )
            Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun DrawerColoredCard(
    bg: Color,
    border: Color,
    title: String,
    titleColor: Color,
    value: String,
    valueColor: Color,
    subLines: List<String>,
    subColor: Color = TextSecondary
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodySmall, color = titleColor)
            Text(
                text = value,
                fontFamily = JetBrainsMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = valueColor,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth()
            )
            subLines.forEach { line ->
                Text(
                    text = line,
                    fontSize = 10.sp,
                    color = subColor,
                    textAlign = TextAlign.End,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

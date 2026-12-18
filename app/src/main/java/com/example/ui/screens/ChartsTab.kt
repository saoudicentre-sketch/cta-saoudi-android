package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.ChartRangeMode
import com.example.data.model.MonthFinance
import com.example.data.model.MonthTotals
import com.example.data.model.Worker
import com.example.ui.components.ExpensesDoughnutCard
import com.example.ui.components.TaxesBarChartCard
import com.example.ui.components.TrendLineChartCard

@Composable
fun ChartsTab(
    currentMonth: String,
    months: Map<String, MonthFinance>,
    workers: List<Worker>,
    totals: MonthTotals,
    rangeMode: ChartRangeMode,
    fromMonth: String,
    toMonth: String,
    isWideScreen: Boolean,
    onRangeModeChange: (ChartRangeMode) -> Unit,
    onCustomRangeClick: () -> Unit,
    onQuickPrint: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (isWideScreen) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    TrendLineChartCard(
                        months = months,
                        workers = workers,
                        activeMonth = currentMonth,
                        rangeMode = rangeMode,
                        fromMonth = fromMonth,
                        toMonth = toMonth,
                        onRangeModeChange = onRangeModeChange,
                        onCustomRangeClick = onCustomRangeClick,
                        onQuickPrint = onQuickPrint,
                        modifier = Modifier.weight(1.3f)
                    )
                    ExpensesDoughnutCard(
                        totals = totals,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        } else {
            item {
                TrendLineChartCard(
                    months = months,
                    workers = workers,
                    activeMonth = currentMonth,
                    rangeMode = rangeMode,
                    fromMonth = fromMonth,
                    toMonth = toMonth,
                    onRangeModeChange = onRangeModeChange,
                    onCustomRangeClick = onCustomRangeClick,
                    onQuickPrint = onQuickPrint
                )
            }
            item {
                ExpensesDoughnutCard(totals = totals)
            }
        }

        item {
            TaxesBarChartCard(totals = totals)
        }
    }
}

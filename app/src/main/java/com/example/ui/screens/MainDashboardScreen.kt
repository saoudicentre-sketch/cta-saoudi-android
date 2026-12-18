package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.List
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ShowChart
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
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
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.MainTab
import com.example.data.model.PrintSelection
import com.example.data.model.SyncState
import com.example.ui.components.AddWorkerDialog
import com.example.ui.components.AppCard
import com.example.ui.components.CustomChartRangeDialog
import com.example.ui.components.DzdWatermarkBackground
import com.example.ui.components.MainDrawerContent
import com.example.ui.components.PrintSelectorDialog
import com.example.ui.components.RotatingCarEmblem
import com.example.ui.theme.Amber400
import com.example.ui.theme.Blue200
import com.example.ui.theme.Blue300
import com.example.ui.theme.Blue400
import com.example.ui.theme.Blue600
import com.example.ui.theme.Blue700
import com.example.ui.theme.Blue950
import com.example.ui.theme.BorderInput
import com.example.ui.theme.BorderLine
import com.example.ui.theme.Emerald400
import com.example.ui.theme.HeaderBg
import com.example.ui.theme.InputBg
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PanelBg
import com.example.ui.theme.SlateBg
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.viewmodel.FinanceUiState
import com.example.ui.viewmodel.FinanceViewModel
import com.example.utils.ExportUtils
import com.example.utils.FormatUtils
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun MainDashboardScreen(
    uiState: FinanceUiState,
    toastEvents: SharedFlow<String>,
    viewModel: FinanceViewModel
) {
    val context = LocalContext.current
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var showCustomRangeDialog by remember { mutableStateOf(false) }

    LaunchedEffect(toastEvents) {
        toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    BackHandler(enabled = drawerState.isOpen || uiState.selectedTab != MainTab.CHARTS) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else {
            viewModel.selectTab(MainTab.CHARTS)
        }
    }

    if (uiState.isAddWorkerDialogOpen) {
        AddWorkerDialog(
            onConfirm = { name, role, salary -> viewModel.addWorker(name, role, salary) },
            onDismiss = { viewModel.setAddWorkerDialogOpen(false) }
        )
    }

    if (uiState.isPrintSelectorOpen) {
        PrintSelectorDialog(
            selection = uiState.printSelection,
            onSelectionChange = viewModel::updatePrintSelection,
            onConfirmPrint = { selection ->
                viewModel.setPrintSelectorOpen(false)
                ExportUtils.printSelectedReportA4(
                    context = context,
                    monthKey = uiState.currentMonth,
                    monthData = uiState.currentMonthData,
                    totals = uiState.currentTotals,
                    workers = uiState.workers,
                    selection = selection
                )
            },
            onDismiss = { viewModel.setPrintSelectorOpen(false) }
        )
    }

    if (showCustomRangeDialog) {
        CustomChartRangeDialog(
            fromMonth = uiState.chartFromMonth,
            toMonth = uiState.chartToMonth,
            onApply = viewModel::setChartCustomRange,
            onDismiss = { showCustomRangeDialog = false }
        )
    }

    val selectedFullDate = "${uiState.currentMonth}-${uiState.selectedDay}"

    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        ModalNavigationDrawer(
            drawerState = drawerState,
            drawerContent = {
                MainDrawerContent(
                    currentMonth = uiState.currentMonth,
                    monthData = uiState.currentMonthData,
                    totals = uiState.currentTotals,
                    selectedTab = uiState.selectedTab,
                    onSelectTab = viewModel::selectTab,
                    onCarriedInChange = viewModel::updateCarriedIn,
                    onTransferNextMonth = viewModel::transferToNextMonth,
                    onCloseDrawer = { scope.launch { drawerState.close() } }
                )
            }
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val isWide = maxWidth >= 720.dp

                Box(modifier = Modifier.fillMaxSize()) {
                    Scaffold(
                        containerColor = SlateBg,
                        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                        contentWindowInsets = WindowInsets(0, 0, 0, 0),
                        topBar = {
                            ObsidianHeader(
                                onSyncClick = viewModel::syncNow
                            )
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(innerPadding)
                        ) {
                            DzdWatermarkBackground()

                            Row(modifier = Modifier.fillMaxSize()) {
                                if (isWide) {
                                    NavigationRail(
                                        containerColor = PanelBg.copy(alpha = 0.92f),
                                        contentColor = TextPrimary,
                                        modifier = Modifier
                                            .fillMaxHeight()
                                            .navigationBarsPadding()
                                    ) {
                                        Spacer(modifier = Modifier.height(12.dp))
                                        MainTab.entries.forEach { tab ->
                                            val selected = uiState.selectedTab == tab
                                            NavigationRailItem(
                                                selected = selected,
                                                onClick = { viewModel.selectTab(tab) },
                                                icon = { Icon(tabIcon(tab), contentDescription = tab.titleAr) },
                                                label = { Text(tab.titleAr, style = MaterialTheme.typography.labelSmall) },
                                                colors = NavigationRailItemDefaults.colors(
                                                    selectedIconColor = Color.White,
                                                    selectedTextColor = Blue300,
                                                    indicatorColor = Blue600,
                                                    unselectedIconColor = TextMuted,
                                                    unselectedTextColor = TextMuted
                                                )
                                            )
                                        }
                                    }
                                }

                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxSize()
                                        .navigationBarsPadding()
                                ) {
                                    // Live clock & sync card
                                    Column(
                                        modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        ClockAndSyncBar(
                                            uiState = uiState,
                                            onSyncClick = viewModel::syncNow
                                        )

                                        // Date Picker (Day / Month / Year / mini clock) + Custom Print button
                                        DateAndPrintControlBar(
                                            currentMonth = uiState.currentMonth,
                                            selectedDay = uiState.selectedDay,
                                            miniTime = uiState.miniTime,
                                            onShiftMonth = viewModel::shiftMonth,
                                            onSelectDay = viewModel::selectDay,
                                            onSelectMonth = viewModel::selectMonth,
                                            onOpenCustomPrint = { viewModel.setPrintSelectorOpen(true) }
                                        )
                                    }

                                    // Active tab content
                                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                        when (uiState.selectedTab) {
                                            MainTab.CHARTS -> ChartsTab(
                                                currentMonth = uiState.currentMonth,
                                                months = uiState.months,
                                                workers = uiState.workers,
                                                totals = uiState.currentTotals,
                                                rangeMode = uiState.chartRangeMode,
                                                fromMonth = uiState.chartFromMonth,
                                                toMonth = uiState.chartToMonth,
                                                isWideScreen = isWide,
                                                onRangeModeChange = viewModel::setChartRangeMode,
                                                onCustomRangeClick = { showCustomRangeDialog = true },
                                                onQuickPrint = {
                                                    ExportUtils.printSelectedReportA4(
                                                        context = context,
                                                        monthKey = uiState.currentMonth,
                                                        monthData = uiState.currentMonthData,
                                                        totals = uiState.currentTotals,
                                                        workers = uiState.workers,
                                                        selection = PrintSelection(summary = true, charts = true)
                                                    )
                                                }
                                            )
                                            MainTab.INCOMES -> DailyIncomeTab(
                                                selectedFullDate = selectedFullDate,
                                                incomes = uiState.currentMonthData.dailyIncomes,
                                                totals = uiState.currentTotals,
                                                onAddIncome = viewModel::addDailyIncome,
                                                onDeleteIncome = viewModel::deleteDailyIncome
                                            )
                                            MainTab.SALARIES -> SalariesTab(
                                                currentMonth = uiState.currentMonth,
                                                workers = uiState.workers,
                                                monthData = uiState.currentMonthData,
                                                onUpdateWorkerFinance = viewModel::updateWorkerFinance,
                                                onOpenAddWorker = { viewModel.setAddWorkerDialogOpen(true) }
                                            )
                                            MainTab.TAXES -> TaxesTab(
                                                currentMonth = uiState.currentMonth,
                                                taxes = uiState.currentMonthData.taxes,
                                                totals = uiState.currentTotals,
                                                onTaxesChange = viewModel::updateTaxes
                                            )
                                            MainTab.EXPENSES -> DailyExpensesTab(
                                                selectedFullDate = selectedFullDate,
                                                currentMonth = uiState.currentMonth,
                                                monthData = uiState.currentMonthData,
                                                workers = uiState.workers,
                                                totals = uiState.currentTotals,
                                                cloudUrl = uiState.settings.cloudUrl,
                                                onAddExpense = viewModel::addManualExpense,
                                                onDeleteExpense = viewModel::deleteManualExpense,
                                                onSaveCloudUrl = viewModel::saveCloudUrl,
                                                onPullCloud = { viewModel.pullCloudNow(silent = false) },
                                                onPushCloud = { viewModel.pushCloudNow(silent = false) },
                                                onSyncNow = viewModel::syncNow,
                                                onExportJsonProvider = { viewModel.getExportJson() },
                                                onImportJson = viewModel::importJson
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Floating Right-Edge Menu Tab ("قائمة رئيسية") matching HTML edge-menu-tab
                    Surface(
                        onClick = { scope.launch { drawerState.open() } },
                        shape = RoundedCornerShape(topEnd = 16.dp, bottomEnd = 16.dp),
                        color = Blue600.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, Blue400.copy(alpha = 0.55f)),
                        shadowElevation = 8.dp,
                        modifier = Modifier
                            .align(Alignment.CenterStart) // RTL Start = physical Right edge!
                            .height(48.dp)
                            .testTag("main_menu_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.List,
                                contentDescription = "قائمة رئيسية",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "قائمة رئيسية",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ObsidianHeader(
    onSyncClick: () -> Unit
) {
    Surface(
        color = HeaderBg.copy(alpha = 0.94f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    RotatingCarEmblem()
                    Column {
                        Text(
                            text = "C.T.A.SAOUDI",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "الإدارة المالية والمحاسبية • بن مهيدي، الطارف (DZD)",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = onSyncClick,
                    modifier = Modifier.testTag("sync_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = stringResource(id = R.string.sync_now),
                        tint = TextPrimary
                    )
                }
            }
            HorizontalDivider(color = Color(0xFF202738))
        }
    }
}

@Composable
private fun ClockAndSyncBar(
    uiState: FinanceUiState,
    onSyncClick: () -> Unit
) {
    AppCard {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = uiState.liveTime,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 18.sp,
                    color = TextPrimary
                )
                Icon(Icons.Rounded.Schedule, contentDescription = null, tint = TextMuted, modifier = Modifier.size(16.dp))
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = uiState.liveGregorianDate,
                    style = MaterialTheme.typography.labelMedium,
                    color = TextPrimary,
                    maxLines = 1
                )
                if (uiState.liveHijriDate.isNotBlank()) {
                    Text(
                        text = uiState.liveHijriDate,
                        style = MaterialTheme.typography.labelSmall,
                        color = Emerald400,
                        maxLines = 1
                    )
                }
                val (syncText, syncColor, syncIcon) = when (val s = uiState.syncState) {
                    is SyncState.Synced -> Triple(s.message, Emerald400, Icons.Rounded.CloudDone)
                    is SyncState.Syncing -> Triple(s.message, Emerald400, Icons.Rounded.CloudSync)
                    is SyncState.LocalOnly -> Triple(s.message, Amber400, Icons.Rounded.CloudDone)
                }
                Row(
                    modifier = Modifier.clickable(onClick = onSyncClick),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(text = syncText, style = MaterialTheme.typography.labelSmall, color = syncColor)
                    Icon(syncIcon, contentDescription = null, tint = syncColor, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
private fun DateAndPrintControlBar(
    currentMonth: String,
    selectedDay: String,
    miniTime: String,
    onShiftMonth: (Int) -> Unit,
    onSelectDay: (String) -> Unit,
    onSelectMonth: (String) -> Unit,
    onOpenCustomPrint: () -> Unit
) {
    val parts = currentMonth.split("-")
    val curYear = parts.getOrNull(0)?.toIntOrNull() ?: Calendar.getInstance().get(Calendar.YEAR)
    val curMonthNum = parts.getOrNull(1)?.toIntOrNull() ?: 1
    val curMonthName = FormatUtils.ARABIC_MONTH_NAMES[(curMonthNum - 1).coerceIn(0, 11)]

    var dayMenuOpen by remember { mutableStateOf(false) }
    var monthMenuOpen by remember { mutableStateOf(false) }
    var yearMenuOpen by remember { mutableStateOf(false) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        AppCard {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(onClick = { onShiftMonth(-1) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "الشهر السابق", tint = TextSecondary)
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    // Day Picker
                    Box {
                        PickerPill(text = selectedDay, mono = true) { dayMenuOpen = true }
                        DropdownMenu(
                            expanded = dayMenuOpen,
                            onDismissRequest = { dayMenuOpen = false },
                            containerColor = PanelBg
                        ) {
                            (1..31).forEach { d ->
                                val ds = d.toString().padStart(2, '0')
                                DropdownMenuItem(
                                    text = { Text(ds, fontFamily = JetBrainsMonoFontFamily, color = TextPrimary) },
                                    onClick = {
                                        dayMenuOpen = false
                                        onSelectDay(ds)
                                    }
                                )
                            }
                        }
                    }

                    // Month Picker
                    Box {
                        PickerPill(text = curMonthName, mono = false) { monthMenuOpen = true }
                        DropdownMenu(
                            expanded = monthMenuOpen,
                            onDismissRequest = { monthMenuOpen = false },
                            containerColor = PanelBg
                        ) {
                            FormatUtils.ARABIC_MONTH_NAMES.forEachIndexed { idx, name ->
                                val ms = (idx + 1).toString().padStart(2, '0')
                                DropdownMenuItem(
                                    text = { Text(name, color = TextPrimary) },
                                    onClick = {
                                        monthMenuOpen = false
                                        onSelectMonth(String.format("%04d-%s", curYear, ms))
                                    }
                                )
                            }
                        }
                    }

                    // Year Picker
                    Box {
                        PickerPill(text = curYear.toString(), mono = true) { yearMenuOpen = true }
                        DropdownMenu(
                            expanded = yearMenuOpen,
                            onDismissRequest = { yearMenuOpen = false },
                            containerColor = PanelBg
                        ) {
                            val nowY = Calendar.getInstance().get(Calendar.YEAR)
                            ((nowY - 5)..(nowY + 3)).forEach { y ->
                                DropdownMenuItem(
                                    text = { Text(y.toString(), fontFamily = JetBrainsMonoFontFamily, color = TextPrimary) },
                                    onClick = {
                                        yearMenuOpen = false
                                        onSelectMonth(String.format("%04d-%02d", y, curMonthNum))
                                    }
                                )
                            }
                        }
                    }

                    // Mini time badge
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Blue950.copy(alpha = 0.75f),
                        border = BorderStroke(1.dp, Blue700.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = miniTime,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = Blue300,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 6.dp)
                        )
                    }
                }

                IconButton(onClick = { onShiftMonth(1) }) {
                    Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "الشهر التالي", tint = TextSecondary)
                }
            }
        }

        Surface(
            onClick = onOpenCustomPrint,
            shape = RoundedCornerShape(14.dp),
            color = PanelBg.copy(alpha = 0.92f),
            border = BorderStroke(1.dp, BorderLine),
            modifier = Modifier
                .align(Alignment.End)
                .height(48.dp)
                .testTag("custom_print_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Rounded.Print, contentDescription = null, tint = Blue400, modifier = Modifier.size(18.dp))
                Text("طباعة مخصصة", style = MaterialTheme.typography.labelLarge, color = Blue200)
            }
        }
    }
}

@Composable
private fun PickerPill(
    text: String,
    mono: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = InputBg,
        border = BorderStroke(1.dp, BorderInput),
        modifier = Modifier.height(48.dp)
    ) {
        Box(
            modifier = Modifier.padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = text,
                fontFamily = if (mono) JetBrainsMonoFontFamily else MaterialTheme.typography.labelMedium.fontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = Color.White,
                maxLines = 1
            )
        }
    }
}

private fun tabIcon(tab: MainTab) = when (tab) {
    MainTab.CHARTS -> Icons.Rounded.ShowChart
    MainTab.INCOMES -> Icons.Rounded.Payments
    MainTab.SALARIES -> Icons.Rounded.Groups
    MainTab.TAXES -> Icons.Rounded.AccountBalance
    MainTab.EXPENSES -> Icons.Rounded.ReceiptLong
}

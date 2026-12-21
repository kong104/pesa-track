package com.example.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.data.TransactionEntity
import com.example.data.TransactionType
import com.example.domain.ReportExporter
import com.example.ui.components.AddTransactionSheet
import com.example.ui.components.CashflowBarChartCard
import com.example.ui.components.DashboardStatsGrid
import com.example.ui.components.EmptyTransactionsCard
import com.example.ui.components.HeroBalanceCard
import com.example.ui.components.MpesaSmsSheet
import com.example.ui.components.QuickActionButtons
import com.example.ui.components.TransactionRowCard
import com.example.ui.components.TransactionsHeaderAndFilters
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun MainScreen(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var activeTransactionSheet by remember { mutableStateOf<TransactionType?>(null) }
    var showMpesaSheet by remember { mutableStateOf(false) }

    val savedMsg = stringResource(R.string.snackbar_saved)
    val mpesaSavedMsg = stringResource(R.string.snackbar_mpesa_saved)
    val deletedMsg = stringResource(R.string.snackbar_deleted)
    val undoLabel = stringResource(R.string.action_undo)
    val reportSavedMsg = stringResource(R.string.snackbar_report_saved)
    val reportFailedMsg = stringResource(R.string.snackbar_report_failed)
    val noDataExportMsg = stringResource(R.string.snackbar_no_data_export)

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val success = withContext(Dispatchers.IO) {
                    try {
                        val content = viewModel.buildReportText()
                        context.contentResolver.openOutputStream(uri)?.use { out ->
                            out.write(content.toByteArray(Charsets.UTF_8))
                        } != null
                    } catch (_: Exception) {
                        false
                    }
                }
                snackbarHostState.showSnackbar(
                    if (success) reportSavedMsg else reportFailedMsg
                )
            }
        }
    }

    val onExportClicked: () -> Unit = {
        if (uiState.allTransactions.isEmpty()) {
            scope.launch {
                snackbarHostState.showSnackbar(noDataExportMsg)
            }
        } else {
            createDocumentLauncher.launch(ReportExporter.defaultFileName())
        }
    }

    val onDeleteWithUndo: (TransactionEntity) -> Unit = { tx ->
        viewModel.deleteTransaction(tx)
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = deletedMsg,
                actionLabel = undoLabel,
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.undoLastDelete()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.navigationBarsPadding()
            )
        }
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val isWideScreen = maxWidth >= 760.dp

            if (isWideScreen) {
                // Adaptive 2-pane tablet/foldable layout
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                ) {
                    PesaTrackTopBar(
                        onDownloadReport = onExportClicked,
                        modifier = Modifier.padding(top = 12.dp, bottom = 14.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxSize(),
                        horizontalArrangement = Arrangement.spacedBy(24.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState())
                                .padding(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            HeroBalanceCard(summary = uiState.summary)
                            DashboardStatsGrid(summary = uiState.summary)
                            QuickActionButtons(
                                onAddIncome = { activeTransactionSheet = TransactionType.INCOME },
                                onAddExpense = { activeTransactionSheet = TransactionType.EXPENSE },
                                onAddMpesaSms = { showMpesaSheet = true }
                            )
                            CashflowBarChartCard(
                                points = uiState.chartPoints,
                                hasActivity = uiState.hasChartActivity
                            )
                        }

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            item {
                                TransactionsHeaderAndFilters(
                                    selectedFilter = uiState.selectedFilter,
                                    count = uiState.filteredTransactions.size,
                                    onSelectFilter = viewModel::setFilter
                                )
                            }
                            if (uiState.filteredTransactions.isEmpty()) {
                                item {
                                    EmptyTransactionsCard(
                                        hasAnyTransactions = uiState.allTransactions.isNotEmpty()
                                    )
                                }
                            } else {
                                items(
                                    items = uiState.filteredTransactions,
                                    key = { it.id }
                                ) { tx ->
                                    TransactionRowCard(
                                        transaction = tx,
                                        onDelete = onDeleteWithUndo
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Clean mobile-first single-column layout
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp),
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 10.dp,
                            bottom = 32.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        item(key = "top_bar") {
                            PesaTrackTopBar(onDownloadReport = onExportClicked)
                        }

                        item(key = "hero_balance") {
                            HeroBalanceCard(summary = uiState.summary)
                        }

                        item(key = "quick_actions") {
                            QuickActionButtons(
                                onAddIncome = { activeTransactionSheet = TransactionType.INCOME },
                                onAddExpense = { activeTransactionSheet = TransactionType.EXPENSE },
                                onAddMpesaSms = { showMpesaSheet = true }
                            )
                        }

                        item(key = "stats_grid") {
                            DashboardStatsGrid(summary = uiState.summary)
                        }

                        item(key = "chart") {
                            CashflowBarChartCard(
                                points = uiState.chartPoints,
                                hasActivity = uiState.hasChartActivity
                            )
                        }

                        item(key = "list_header") {
                            Spacer(modifier = Modifier.height(4.dp))
                            TransactionsHeaderAndFilters(
                                selectedFilter = uiState.selectedFilter,
                                count = uiState.filteredTransactions.size,
                                onSelectFilter = viewModel::setFilter
                            )
                        }

                        if (uiState.filteredTransactions.isEmpty()) {
                            item(key = "empty_state") {
                                EmptyTransactionsCard(
                                    hasAnyTransactions = uiState.allTransactions.isNotEmpty()
                                )
                            }
                        } else {
                            items(
                                items = uiState.filteredTransactions,
                                key = { it.id }
                            ) { tx ->
                                TransactionRowCard(
                                    transaction = tx,
                                    onDelete = onDeleteWithUndo
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    activeTransactionSheet?.let { initialType ->
        AddTransactionSheet(
            initialType = initialType,
            onDismiss = { activeTransactionSheet = null },
            onSave = { type, amount, category, note, dateIso ->
                viewModel.addTransaction(
                    type = type,
                    amount = amount,
                    category = category,
                    note = note,
                    dateIso = dateIso
                )
                activeTransactionSheet = null
                scope.launch { snackbarHostState.showSnackbar(savedMsg) }
            }
        )
    }

    if (showMpesaSheet) {
        MpesaSmsSheet(
            onDismiss = { showMpesaSheet = false },
            onSaveParsed = { type, amount, category, note, dateIso, refCode ->
                viewModel.addTransaction(
                    type = type,
                    amount = amount,
                    category = category,
                    note = note,
                    dateIso = dateIso,
                    source = "MPESA",
                    mpesaRef = refCode
                )
                showMpesaSheet = false
                scope.launch { snackbarHostState.showSnackbar(mpesaSavedMsg) }
            }
        )
    }
}

@Composable
private fun PesaTrackTopBar(
    onDownloadReport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f).padding(end = 8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.AccountBalanceWallet,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                    Text(
                        text = stringResource(R.string.app_tagline),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }
            }

            OutlinedButton(
                onClick = onDownloadReport,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.primary
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier.testTag("download_report_button")
            ) {
                Icon(
                    imageVector = Icons.Outlined.Download,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = stringResource(R.string.action_download_report),
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1
                )
            }
        }
    }
}

package com.example.split_expenses.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.split_expenses.ui.dialogs.AddEditExpenseDialog
import com.example.split_expenses.ui.dialogs.AddEditGroupDialog
import com.example.split_expenses.ui.dialogs.ManageGroupsDialog
import com.example.split_expenses.ui.dialogs.PrivacyPolicyDialog
import com.example.split_expenses.ui.dialogs.SettingsDialog
import com.example.split_expenses.ui.dialogs.SettlementDialog
import com.example.split_expenses.ui.viewmodel.MainViewModel
import com.example.split_expenses.util.ReportExporter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val context = LocalContext.current

    val currency by viewModel.selectedCurrency.collectAsState()
    val theme by viewModel.selectedTheme.collectAsState()
    val allGroups by viewModel.allGroups.collectAsState()
    val activeGroup by viewModel.activeGroup.collectAsState()
    val expenses by viewModel.expenses.collectAsState()
    val settlements by viewModel.settlements.collectAsState()

    val selectedTab by viewModel.selectedTab.collectAsState()
    val selectedMemberForIndividual by viewModel.selectedMemberForIndividual.collectAsState()

    val showAddGroupDialog by viewModel.showAddGroupDialog.collectAsState()
    val editingGroup by viewModel.editingGroup.collectAsState()
    val showAddExpenseDialog by viewModel.showAddExpenseDialog.collectAsState()
    val editingExpense by viewModel.editingExpense.collectAsState()
    val showSettingsDialog by viewModel.showSettingsDialog.collectAsState()
    val showManageGroupsDialog by viewModel.showManageGroupsDialog.collectAsState()
    val showPrivacyPolicyDialog by viewModel.showPrivacyPolicyDialog.collectAsState()
    val showSettlementDialog by viewModel.showSettlementDialog.collectAsState()

    val prefilledPayer by viewModel.prefilledSettlementPayer.collectAsState()
    val prefilledReceiver by viewModel.prefilledSettlementReceiver.collectAsState()
    val prefilledAmount by viewModel.prefilledSettlementAmount.collectAsState()

    var groupMenuExpanded by remember { mutableStateOf(false) }
    var exportMenuExpanded by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { groupMenuExpanded = true }
                                .padding(vertical = 4.dp, horizontal = 8.dp)
                        ) {
                            Icon(Icons.Default.Group, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = activeGroup?.name ?: "Split Expenses",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Icon(Icons.Default.ArrowDropDown, contentDescription = "Switch Group", tint = MaterialTheme.colorScheme.onPrimaryContainer)
                        }

                        DropdownMenu(
                            expanded = groupMenuExpanded,
                            onDismissRequest = { groupMenuExpanded = false }
                        ) {
                            Text(
                                text = "Select Group / Trip",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            HorizontalDivider()

                            allGroups.forEach { group ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = group.name,
                                            fontWeight = if (group.id == activeGroup?.id) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        viewModel.selectGroup(group.id)
                                        groupMenuExpanded = false
                                    }
                                )
                            }

                            HorizontalDivider()
                            DropdownMenuItem(
                                text = { Text("+ Create New Group", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold) },
                                onClick = {
                                    groupMenuExpanded = false
                                    viewModel.openAddGroupDialog(null)
                                }
                            )
                        }
                    }
                },
                actions = {
                    // Export Report Button
                    IconButton(onClick = { exportMenuExpanded = true }) {
                        Icon(Icons.Default.Share, contentDescription = "Export Report")
                    }

                    DropdownMenu(
                        expanded = exportMenuExpanded,
                        onDismissRequest = { exportMenuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Export PDF Report") },
                            leadingIcon = { Icon(Icons.Default.PictureAsPdf, contentDescription = null) },
                            onClick = {
                                exportMenuExpanded = false
                                activeGroup?.let { group ->
                                    ReportExporter.exportPdf(context, group, expenses, settlements, currency)
                                }
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Export CSV File") },
                            leadingIcon = { Icon(Icons.Default.TableChart, contentDescription = null) },
                            onClick = {
                                exportMenuExpanded = false
                                activeGroup?.let { group ->
                                    ReportExporter.exportCsv(context, group, expenses, settlements, currency)
                                }
                            }
                        )
                    }

                    // Settings Button
                    IconButton(onClick = { viewModel.openSettingsDialog() }) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        },
        floatingActionButton = {
            if (activeGroup != null) {
                ExtendedFloatingActionButton(
                    onClick = { viewModel.openAddExpenseDialog(null) },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) },
                    text = { Text("Add Expense") }
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val group = activeGroup

            if (group == null) {
                // Empty state when no groups exist
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(32.dp)
                    ) {
                        Icon(
                            Icons.Default.Group,
                            contentDescription = null,
                            modifier = Modifier.padding(16.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "No groups created yet.",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Create a group to start adding expenses and splitting costs with friends!",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        ExtendedFloatingActionButton(
                            onClick = { viewModel.openAddGroupDialog(null) },
                            icon = { Icon(Icons.Default.Add, contentDescription = null) },
                            text = { Text("Create Group") }
                        )
                    }
                }
            } else {
                // Active Group Header Banner
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Active Group: ${group.name}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Members (${group.members.size}): ${group.members.joinToString(", ")}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(onClick = { viewModel.openAddGroupDialog(group) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit Group", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }

                // 3 Main Tabs
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { viewModel.selectTab(0) },
                        text = { Text("Summary") }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { viewModel.selectTab(1) },
                        text = { Text("Detailed Transactions") }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = { viewModel.selectTab(2) },
                        text = { Text("Individual Expenses") }
                    )
                }

                // Tab Content
                Box(modifier = Modifier.weight(1f)) {
                    when (selectedTab) {
                        0 -> SummaryTabScreen(
                            group = group,
                            expenses = expenses,
                            settlements = settlements,
                            currency = currency,
                            onMarkSettled = { payer, receiver, amount ->
                                viewModel.openSettlementDialog(payer, receiver, amount)
                            },
                            onRecordCustomSettlement = {
                                viewModel.openSettlementDialog()
                            },
                            onDeleteSettlement = { settlement ->
                                viewModel.deleteSettlement(settlement)
                            }
                        )

                        1 -> TransactionsTabScreen(
                            group = group,
                            expenses = expenses,
                            settlements = settlements,
                            currency = currency,
                            onEditExpense = { expense ->
                                viewModel.openAddExpenseDialog(expense)
                            },
                            onDeleteExpense = { expense ->
                                viewModel.deleteExpense(expense)
                            },
                            onDeleteSettlement = { settlement ->
                                viewModel.deleteSettlement(settlement)
                            }
                        )

                        2 -> IndividualExpensesTabScreen(
                            group = group,
                            expenses = expenses,
                            settlements = settlements,
                            currency = currency,
                            selectedMember = selectedMemberForIndividual,
                            onSelectMember = { member ->
                                viewModel.selectMemberForIndividual(member)
                            }
                        )
                    }
                }
            }
        }
    }

    // Dialogs
    if (showAddGroupDialog) {
        AddEditGroupDialog(
            groupToEdit = editingGroup,
            onDismiss = { viewModel.closeAddGroupDialog() },
            onSave = { name, description, members ->
                viewModel.saveGroup(name, description, members)
            }
        )
    }

    if (showAddExpenseDialog && activeGroup != null) {
        AddEditExpenseDialog(
            expenseToEdit = editingExpense,
            groupMembers = activeGroup?.members ?: emptyList(),
            currency = currency,
            onDismiss = { viewModel.closeAddExpenseDialog() },
            onSave = { title, totalAmount, dateMillis, paidByMember, splitType, shares ->
                viewModel.saveExpense(
                    title = title,
                    totalAmount = totalAmount,
                    dateMillis = dateMillis,
                    paidByMember = paidByMember,
                    splitType = splitType,
                    shares = shares
                )
            }
        )
    }

    if (showSettlementDialog && activeGroup != null) {
        SettlementDialog(
            groupMembers = activeGroup?.members ?: emptyList(),
            currency = currency,
            prefilledPayer = prefilledPayer,
            prefilledReceiver = prefilledReceiver,
            prefilledAmount = prefilledAmount,
            onDismiss = { viewModel.closeSettlementDialog() },
            onSave = { payer, receiver, amount ->
                viewModel.saveSettlement(payer, receiver, amount)
            }
        )
    }

    if (showSettingsDialog) {
        SettingsDialog(
            currentCurrency = currency,
            currentTheme = theme,
            onDismiss = { viewModel.closeSettingsDialog() },
            onSaveCurrency = { selectedCurrency ->
                viewModel.setCurrency(selectedCurrency)
            },
            onSaveTheme = { selectedTheme ->
                viewModel.setTheme(selectedTheme)
            },
            onOpenPrivacyPolicy = {
                viewModel.openPrivacyPolicyDialog()
            },
            onOpenManageGroups = {
                viewModel.openManageGroupsDialog()
            }
        )
    }

    if (showManageGroupsDialog) {
        ManageGroupsDialog(
            groups = allGroups,
            activeGroup = activeGroup,
            onDismiss = { viewModel.closeManageGroupsDialog() },
            onSelectGroup = { group ->
                viewModel.selectGroup(group.id)
            },
            onDeleteGroup = { group ->
                viewModel.deleteGroup(group)
            }
        )
    }

    if (showPrivacyPolicyDialog) {
        PrivacyPolicyDialog(
            onDismiss = { viewModel.closePrivacyPolicyDialog() }
        )
    }
}

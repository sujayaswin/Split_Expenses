package com.example.split_expenses.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.split_expenses.data.model.Currency
import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.Group
import com.example.split_expenses.data.model.Settlement
import com.example.split_expenses.util.SettlementCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

sealed class TransactionItem {
    data class ExpenseItem(val expense: Expense) : TransactionItem()
    data class SettlementItem(val settlement: Settlement) : TransactionItem()

    val dateMillis: Long
        get() = when (this) {
            is ExpenseItem -> expense.dateMillis
            is SettlementItem -> settlement.dateMillis
        }
}

@Composable
fun TransactionsTabScreen(
    group: Group,
    expenses: List<Expense>,
    settlements: List<Settlement>,
    currency: Currency,
    onEditExpense: (Expense) -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onDeleteSettlement: (Settlement) -> Unit
) {
    var filterType by remember { mutableStateOf("All") } // "All", "Expenses", "Settlements"

    val allTransactions = remember(expenses, settlements, filterType) {
        val list = mutableListOf<TransactionItem>()
        if (filterType == "All" || filterType == "Expenses") {
            list.addAll(expenses.map { TransactionItem.ExpenseItem(it) })
        }
        if (filterType == "All" || filterType == "Settlements") {
            list.addAll(settlements.map { TransactionItem.SettlementItem(it) })
        }
        list.sortByDescending { it.dateMillis }
        list
    }

    val dateFormatter = remember {
        SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Filter Chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilterChip(
                selected = filterType == "All",
                onClick = { filterType = "All" },
                label = { Text("All (${expenses.size + settlements.size})") }
            )
            FilterChip(
                selected = filterType == "Expenses",
                onClick = { filterType = "Expenses" },
                label = { Text("Expenses (${expenses.size})") }
            )
            FilterChip(
                selected = filterType == "Settlements",
                onClick = { filterType = "Settlements" },
                label = { Text("Settlements (${settlements.size})") }
            )
        }

        if (allTransactions.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    Icons.Default.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.padding(16.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "No transactions recorded yet.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 88.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(allTransactions) { item ->
                    when (item) {
                        is TransactionItem.ExpenseItem -> {
                            ExpenseCardItem(
                                expense = item.expense,
                                groupMembers = group.members,
                                currency = currency,
                                dateFormatter = dateFormatter,
                                onEdit = { onEditExpense(item.expense) },
                                onDelete = { onDeleteExpense(item.expense) }
                            )
                        }

                        is TransactionItem.SettlementItem -> {
                            SettlementCardItem(
                                settlement = item.settlement,
                                currency = currency,
                                dateFormatter = dateFormatter,
                                onDelete = { onDeleteSettlement(item.settlement) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseCardItem(
    expense: Expense,
    groupMembers: List<String>,
    currency: Currency,
    dateFormatter: SimpleDateFormat,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateStr = remember(expense.dateMillis) {
        dateFormatter.format(Date(expense.dateMillis))
    }

    val sharedMembers = remember(expense, groupMembers) {
        groupMembers.filter {
            SettlementCalculator.calculateMemberShareForExpense(expense, it, groupMembers) > 0
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = expense.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = dateStr,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${currency.symbol}${String.format(Locale.US, "%.2f", expense.totalAmount)}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )

                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit Expense")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Delete Expense",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Paid by: ${expense.paidByMember}",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Shared by (${sharedMembers.size}): ${sharedMembers.joinToString(", ")}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Split mode: ${expense.splitType.name}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun SettlementCardItem(
    settlement: Settlement,
    currency: Currency,
    dateFormatter: SimpleDateFormat,
    onDelete: () -> Unit
) {
    val dateStr = remember(settlement.dateMillis) {
        dateFormatter.format(Date(settlement.dateMillis))
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Settlement Payment",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.7f)
                )
                Text(
                    text = "${settlement.payerMember} ➔ ${settlement.receiverMember}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Text(
                    text = dateStr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "${currency.symbol}${String.format(Locale.US, "%.2f", settlement.amount)}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Delete Settlement",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

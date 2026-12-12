package com.example.split_expenses.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.split_expenses.data.model.Currency
import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.Group
import com.example.split_expenses.data.model.Settlement
import com.example.split_expenses.util.MemberSummary
import com.example.split_expenses.util.SettlementCalculator
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IndividualExpensesTabScreen(
    group: Group,
    expenses: List<Expense>,
    settlements: List<Settlement>,
    currency: Currency,
    selectedMember: String?,
    onSelectMember: (String) -> Unit
) {
    val members = group.members
    var activeMember by remember(selectedMember, members) {
        mutableStateOf(selectedMember?.takeIf { members.contains(it) } ?: members.firstOrNull() ?: "")
    }

    val summaries = remember(members, expenses, settlements) {
        SettlementCalculator.computeMemberSummaries(members, expenses, settlements)
    }

    val memberSummary = summaries.find { it.memberName == activeMember }

    val memberBreakdown = remember(activeMember, members, expenses) {
        if (activeMember.isBlank()) emptyList()
        else SettlementCalculator.getMemberExpenseBreakdown(activeMember, members, expenses)
    }

    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(bottom = 88.dp),
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // 1. Overall Group Share Distribution Pie Chart
        item {
            GroupSharePieChart(
                groupName = group.name,
                summaries = summaries,
                currency = currency
            )
        }

        // 2. Select Group Member Section (Placed below the Pie Chart)
        item {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Select Group Member:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    members.forEach { member ->
                        FilterChip(
                            selected = (member == activeMember),
                            onClick = {
                                activeMember = member
                                onSelectMember(member)
                            },
                            label = { Text(member) },
                            leadingIcon = {
                                Icon(Icons.Default.Person, contentDescription = null)
                            }
                        )
                    }
                }
            }
        }

        // 3. Selected Member's Trip Summary Card
        if (activeMember.isNotBlank()) {
            item {
                memberSummary?.let { summary ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "${summary.memberName}'s Trip Summary",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Total Paid out",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "${currency.symbol}${String.format(Locale.US, "%.2f", summary.totalPaid)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Column {
                                    Text(
                                        text = "Total Share cost",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        text = "${currency.symbol}${String.format(Locale.US, "%.2f", summary.totalShare)}",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }

                                Column {
                                    Text(
                                        text = "Net Balance",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                                    )
                                    val isGetBack = summary.netBalance >= 0.01
                                    val isOwes = summary.netBalance <= -0.01
                                    val badgeColor = when {
                                        isGetBack -> Color(0xFF2E7D32)
                                        isOwes -> Color(0xFFC62828)
                                        else -> MaterialTheme.colorScheme.onPrimaryContainer
                                    }
                                    val text = when {
                                        isGetBack -> "+${currency.symbol}${String.format(Locale.US, "%.2f", summary.netBalance)}"
                                        isOwes -> "-${currency.symbol}${String.format(Locale.US, "%.2f", -summary.netBalance)}"
                                        else -> "0.00"
                                    }
                                    Text(
                                        text = text,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = badgeColor
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 4. Section Title
            item {
                Text(
                    text = "Individual Expenses for $activeMember (${memberBreakdown.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            // 5. List of Individual Expense Breakdown Cards
            if (memberBreakdown.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Text(
                            text = "$activeMember has no individual expenses in this group yet.",
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(memberBreakdown) { item ->
                    val expense = item.expense
                    val dateStr = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(expense.dateMillis))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = expense.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "$dateStr • Paid by ${expense.paidByMember}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = "Total: ${currency.symbol}${String.format(Locale.US, "%.2f", expense.totalAmount)}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${activeMember}'s Share: ${currency.symbol}${String.format(Locale.US, "%.2f", item.myShare)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.primary
                                )

                                if (item.paidByMe > 0) {
                                    Text(
                                        text = "${activeMember} Paid: ${currency.symbol}${String.format(Locale.US, "%.2f", item.paidByMe)}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF2E7D32)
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
fun GroupSharePieChart(
    groupName: String,
    summaries: List<MemberSummary>,
    currency: Currency,
    modifier: Modifier = Modifier
) {
    val itemsWithShare = summaries.filter { it.totalShare > 0.001 }
    val totalShareSum = itemsWithShare.sumOf { it.totalShare }

    val sliceColors = listOf(
        Color(0xFFB45309), // Amber Bronze
        Color(0xFF0D9488), // Teal
        Color(0xFFD97706), // Amber
        Color(0xFFEA580C), // Orange
        Color(0xFF4F46E5), // Indigo
        Color(0xFF059669), // Emerald
        Color(0xFFDB2777), // Pink
        Color(0xFF7C3AED)  // Violet
    )

    val strokeWidthPx = with(LocalDensity.current) { 22.dp.toPx() }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Group Member Share Distribution",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (totalShareSum <= 0.001) {
                Text(
                    text = "No expenses added to $groupName yet.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Donut Chart Canvas
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(130.dp)
                    ) {
                        Canvas(modifier = Modifier.size(110.dp)) {
                            var startAngle = -90f
                            itemsWithShare.forEachIndexed { index, item ->
                                val sweepAngle = (item.totalShare / totalShareSum * 360f).toFloat()
                                val color = sliceColors[index % sliceColors.size]
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    style = Stroke(width = strokeWidthPx)
                                )
                                startAngle += sweepAngle
                            }
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "Group Total",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${currency.symbol}${String.format(Locale.US, "%.0f", totalShareSum)}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Legend list for all members
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        itemsWithShare.forEachIndexed { index, item ->
                            val color = sliceColors[index % sliceColors.size]
                            val pct = (item.totalShare / totalShareSum * 100)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .background(color, shape = CircleShape)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = item.memberName,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "${currency.symbol}${String.format(Locale.US, "%.0f", item.totalShare)} (${String.format(Locale.US, "%.0f", pct)}%)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(start = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

package com.example.split_expenses.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.split_expenses.data.model.Currency
import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.SplitType
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditExpenseDialog(
    expenseToEdit: Expense?,
    groupMembers: List<String>,
    currency: Currency,
    onDismiss: () -> Unit,
    onSave: (
        title: String,
        totalAmount: Double,
        dateMillis: Long,
        paidByMember: String,
        splitType: SplitType,
        shares: Map<String, Double>
    ) -> Unit
) {
    var title by remember { mutableStateOf(expenseToEdit?.title ?: "") }
    var totalAmountText by remember {
        mutableStateOf(expenseToEdit?.totalAmount?.let { String.format(Locale.US, "%.2f", it) } ?: "")
    }
    var paidByMember by remember {
        mutableStateOf(expenseToEdit?.paidByMember ?: groupMembers.firstOrNull() ?: "")
    }
    var paidByExpanded by remember { mutableStateOf(false) }

    var selectedSplitType by remember {
        mutableStateOf(expenseToEdit?.splitType ?: SplitType.EQUAL)
    }

    // 1. Independent state for Equal Split Mode
    val equalSharesMap = remember {
        mutableStateMapOf<String, String>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.EQUAL) expenseToEdit.shares[member] else null
                put(member, existing?.let { String.format(Locale.US, "%.0f", it) } ?: "1")
            }
        }
    }

    val includedMembersMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.EQUAL) expenseToEdit.shares[member] else null
                put(member, existing == null || existing > 0)
            }
        }
    }

    // 2. Independent state for Exact Amounts Mode (Default: "0")
    val exactAmountsMap = remember {
        mutableStateMapOf<String, String>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.EXACT) expenseToEdit.shares[member] else null
                put(member, existing?.let { String.format(Locale.US, "%.2f", it) } ?: "0")
            }
        }
    }

    // 3. Independent state for Percentage Mode (Default: "0")
    val percentageMap = remember {
        mutableStateMapOf<String, String>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.PERCENTAGE) expenseToEdit.shares[member] else null
                put(member, existing?.let { String.format(Locale.US, "%.1f", it) } ?: "0")
            }
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (expenseToEdit != null) "Edit Expense" else "Add Expense")
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Title / Item Description*") },
                    shape = RoundedCornerShape(14.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = totalAmountText,
                    onValueChange = {
                        totalAmountText = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Total Amount (${currency.symbol})*") },
                    shape = RoundedCornerShape(14.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Paid By Dropdown
                ExposedDropdownMenuBox(
                    expanded = paidByExpanded,
                    onExpandedChange = { paidByExpanded = !paidByExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = paidByMember,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Paid By*") },
                        shape = RoundedCornerShape(14.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = paidByExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = paidByExpanded,
                        onDismissRequest = { paidByExpanded = false }
                    ) {
                        groupMembers.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member) },
                                onClick = {
                                    paidByMember = member
                                    paidByExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Split Options",
                    style = MaterialTheme.typography.titleMedium
                )
                Spacer(modifier = Modifier.height(8.dp))

                PrimaryTabRow(
                    selectedTabIndex = selectedSplitType.ordinal,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Tab(
                        selected = selectedSplitType == SplitType.EQUAL,
                        onClick = {
                            selectedSplitType = SplitType.EQUAL
                            errorMessage = null
                        },
                        text = { Text("Equal / Shares") }
                    )
                    Tab(
                        selected = selectedSplitType == SplitType.EXACT,
                        onClick = {
                            selectedSplitType = SplitType.EXACT
                            errorMessage = null
                        },
                        text = { Text("Exact Amounts") }
                    )
                    Tab(
                        selected = selectedSplitType == SplitType.PERCENTAGE,
                        onClick = {
                            selectedSplitType = SplitType.PERCENTAGE
                            errorMessage = null
                        },
                        text = { Text("Percentage") }
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                when (selectedSplitType) {
                    SplitType.EQUAL -> {
                        Text(
                            text = "Select who shared this expense and optional share weight:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = includedMembersMap[member] ?: true,
                                    onCheckedChange = { includedMembersMap[member] = it }
                                )
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                if (includedMembersMap[member] == true) {
                                    OutlinedTextField(
                                        value = equalSharesMap[member] ?: "1",
                                        onValueChange = { equalSharesMap[member] = it },
                                        label = { Text("Shares") },
                                        shape = RoundedCornerShape(16.dp),
                                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.width(96.dp)
                                    )
                                }
                            }
                        }
                    }

                    SplitType.EXACT -> {
                        val parsedTotal = totalAmountText.toDoubleOrNull() ?: 0.0
                        val currentSum = exactAmountsMap.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                        val remaining = parsedTotal - currentSum

                        Text(
                            text = "Specify exact amount per person. Total: ${currency.symbol}${String.format(Locale.US, "%.2f", parsedTotal)} | Remaining: ${currency.symbol}${String.format(Locale.US, "%.2f", remaining)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (kotlin.math.abs(remaining) < 0.01) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedTextField(
                                    value = exactAmountsMap[member] ?: "0",
                                    onValueChange = { exactAmountsMap[member] = it },
                                    label = { Text(currency.symbol) },
                                    shape = RoundedCornerShape(16.dp),
                                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.width(112.dp)
                                )
                            }
                        }
                    }

                    SplitType.PERCENTAGE -> {
                        val currentSumPct = percentageMap.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                        val remainingPct = 100.0 - currentSumPct

                        Text(
                            text = "Specify percentage per person. Total: ${String.format(Locale.US, "%.1f", currentSumPct)}% | Remaining: ${String.format(Locale.US, "%.1f", remainingPct)}%",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (kotlin.math.abs(remainingPct) < 0.1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                                OutlinedTextField(
                                    value = percentageMap[member] ?: "0",
                                    onValueChange = { percentageMap[member] = it },
                                    label = { Text("%") },
                                    shape = RoundedCornerShape(16.dp),
                                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.width(96.dp)
                                )
                            }
                        }
                    }
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsedAmount = totalAmountText.toDoubleOrNull()
                    if (title.isBlank()) {
                        errorMessage = "Please enter expense title"
                        return@Button
                    }
                    if (parsedAmount == null || parsedAmount <= 0) {
                        errorMessage = "Please enter a valid total amount"
                        return@Button
                    }

                    val finalShares = mutableMapOf<String, Double>()

                    when (selectedSplitType) {
                        SplitType.EQUAL -> {
                            val included = groupMembers.filter { includedMembersMap[it] == true }
                            if (included.isEmpty()) {
                                errorMessage = "Select at least one member sharing this expense"
                                return@Button
                            }
                            included.forEach { member ->
                                val weight = equalSharesMap[member]?.toDoubleOrNull() ?: 1.0
                                finalShares[member] = if (weight > 0) weight else 1.0
                            }
                        }

                        SplitType.EXACT -> {
                            var sumExact = 0.0
                            groupMembers.forEach { member ->
                                val amt = exactAmountsMap[member]?.toDoubleOrNull() ?: 0.0
                                finalShares[member] = amt
                                sumExact += amt
                            }
                            if (kotlin.math.abs(sumExact - parsedAmount) > 0.05) {
                                errorMessage = "Sum of exact amounts (${currency.symbol}${String.format(Locale.US, "%.2f", sumExact)}) must equal total amount (${currency.symbol}${String.format(Locale.US, "%.2f", parsedAmount)})"
                                return@Button
                            }
                        }

                        SplitType.PERCENTAGE -> {
                            var sumPct = 0.0
                            groupMembers.forEach { member ->
                                val pct = percentageMap[member]?.toDoubleOrNull() ?: 0.0
                                finalShares[member] = pct
                                sumPct += pct
                            }
                            if (kotlin.math.abs(sumPct - 100.0) > 0.5) {
                                errorMessage = "Sum of percentages (${String.format(Locale.US, "%.1f", sumPct)}%) must equal 100%"
                                return@Button
                            }
                        }
                    }

                    onSave(
                        title.trim(),
                        parsedAmount,
                        expenseToEdit?.dateMillis ?: System.currentTimeMillis(),
                        paidByMember,
                        selectedSplitType,
                        finalShares
                    )
                }
            ) {
                Text("Save Expense")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

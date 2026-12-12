package com.example.split_expenses.ui.dialogs

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
    var splitTypeExpanded by remember { mutableStateOf(false) }

    // 1. Equal Split Mode (Strictly checkboxes - no numbers input)
    val equalIncludedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.EQUAL) expenseToEdit.shares[member] else null
                put(member, existing == null || existing > 0)
            }
        }
    }

    // 2. Weighted Shares Mode (Checkboxes + Share count)
    val weightedSharesMap = remember {
        mutableStateMapOf<String, String>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.SHARES) expenseToEdit.shares[member] else null
                put(member, existing?.let { String.format(Locale.US, "%.0f", it) } ?: "1")
            }
        }
    }
    val weightedIncludedMap = remember {
        mutableStateMapOf<String, Boolean>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.SHARES) expenseToEdit.shares[member] else null
                put(member, existing == null || existing > 0)
            }
        }
    }

    // 3. Exact Amounts Mode (Default: "0")
    val exactAmountsMap = remember {
        mutableStateMapOf<String, String>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.EXACT) expenseToEdit.shares[member] else null
                put(member, existing?.let { String.format(Locale.US, "%.2f", it) } ?: "0")
            }
        }
    }

    // 4. Percentage Mode (Default: "0")
    val percentageMap = remember {
        mutableStateMapOf<String, String>().apply {
            groupMembers.forEach { member ->
                val existing = if (expenseToEdit?.splitType == SplitType.PERCENTAGE) expenseToEdit.shares[member] else null
                put(member, existing?.let { String.format(Locale.US, "%.1f", it) } ?: "0")
            }
        }
    }

    var errorMessage by remember { mutableStateOf<String?>(null) }

    val splitTypeLabel = when (selectedSplitType) {
        SplitType.EQUAL -> "Equal Split"
        SplitType.SHARES -> "Weighted Shares"
        SplitType.EXACT -> "Exact Amounts"
        SplitType.PERCENTAGE -> "Percentage"
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (expenseToEdit != null) "Edit Expense" else "Add Expense",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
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
                    label = { Text("Title / Item Description*", fontSize = 13.sp) },
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

                OutlinedTextField(
                    value = totalAmountText,
                    onValueChange = {
                        totalAmountText = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Total Amount (${currency.symbol})*", fontSize = 13.sp) },
                    textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                    shape = RoundedCornerShape(12.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(6.dp))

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
                        label = { Text("Paid By*", fontSize = 13.sp) },
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                        shape = RoundedCornerShape(12.dp),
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
                                text = { Text(member, fontSize = 13.sp) },
                                onClick = {
                                    paidByMember = member
                                    paidByExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Split Mode Dropdown
                ExposedDropdownMenuBox(
                    expanded = splitTypeExpanded,
                    onExpandedChange = { splitTypeExpanded = !splitTypeExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = splitTypeLabel,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Split Option*", fontSize = 13.sp) },
                        textStyle = LocalTextStyle.current.copy(fontSize = 14.sp),
                        shape = RoundedCornerShape(12.dp),
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = splitTypeExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = splitTypeExpanded,
                        onDismissRequest = { splitTypeExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Equal Split", fontSize = 13.sp) },
                            onClick = {
                                selectedSplitType = SplitType.EQUAL
                                splitTypeExpanded = false
                                errorMessage = null
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Weighted Shares", fontSize = 13.sp) },
                            onClick = {
                                selectedSplitType = SplitType.SHARES
                                splitTypeExpanded = false
                                errorMessage = null
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Exact Amounts", fontSize = 13.sp) },
                            onClick = {
                                selectedSplitType = SplitType.EXACT
                                splitTypeExpanded = false
                                errorMessage = null
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Percentage", fontSize = 13.sp) },
                            onClick = {
                                selectedSplitType = SplitType.PERCENTAGE
                                splitTypeExpanded = false
                                errorMessage = null
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                when (selectedSplitType) {
                    SplitType.EQUAL -> {
                        Text(
                            text = "Uncheck members who did not participate:",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = equalIncludedMap[member] ?: true,
                                    onCheckedChange = { equalIncludedMap[member] = it }
                                )
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.sp
                                )
                            }
                        }
                    }

                    SplitType.SHARES -> {
                        Text(
                            text = "Specify share weights per member:",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 1.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Checkbox(
                                    checked = weightedIncludedMap[member] ?: true,
                                    onCheckedChange = { weightedIncludedMap[member] = it }
                                )
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.sp
                                )
                                if (weightedIncludedMap[member] == true) {
                                    OutlinedTextField(
                                        value = weightedSharesMap[member] ?: "1",
                                        onValueChange = { weightedSharesMap[member] = it },
                                        placeholder = { Text("1", textAlign = TextAlign.Center, fontSize = 12.sp, modifier = Modifier.fillMaxWidth()) },
                                        shape = RoundedCornerShape(8.dp),
                                        textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 13.sp),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                        singleLine = true,
                                        modifier = Modifier.width(68.dp)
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
                            text = "Total: ${currency.symbol}${String.format(Locale.US, "%.2f", parsedTotal)} | Remaining: ${currency.symbol}${String.format(Locale.US, "%.2f", remaining)}",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 12.sp,
                            color = if (kotlin.math.abs(remaining) < 0.01) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.sp
                                )
                                OutlinedTextField(
                                    value = exactAmountsMap[member] ?: "0",
                                    onValueChange = { exactAmountsMap[member] = it },
                                    placeholder = { Text("0", textAlign = TextAlign.Center, fontSize = 12.sp, modifier = Modifier.fillMaxWidth()) },
                                    shape = RoundedCornerShape(8.dp),
                                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 13.sp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.width(76.dp)
                                )
                            }
                        }
                    }

                    SplitType.PERCENTAGE -> {
                        val currentSumPct = percentageMap.values.sumOf { it.toDoubleOrNull() ?: 0.0 }
                        val remainingPct = 100.0 - currentSumPct

                        Text(
                            text = "Total: ${String.format(Locale.US, "%.1f", currentSumPct)}% | Remaining: ${String.format(Locale.US, "%.1f", remainingPct)}%",
                            style = MaterialTheme.typography.labelMedium,
                            fontSize = 12.sp,
                            color = if (kotlin.math.abs(remainingPct) < 0.1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                        )
                        Spacer(modifier = Modifier.height(4.dp))

                        groupMembers.forEach { member ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = member,
                                    modifier = Modifier.weight(1f),
                                    style = MaterialTheme.typography.bodySmall,
                                    fontSize = 13.sp
                                )
                                OutlinedTextField(
                                    value = percentageMap[member] ?: "0",
                                    onValueChange = { percentageMap[member] = it },
                                    placeholder = { Text("0%", textAlign = TextAlign.Center, fontSize = 12.sp, modifier = Modifier.fillMaxWidth()) },
                                    shape = RoundedCornerShape(8.dp),
                                    textStyle = LocalTextStyle.current.copy(textAlign = TextAlign.Center, fontSize = 13.sp),
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    singleLine = true,
                                    modifier = Modifier.width(68.dp)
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
                        modifier = Modifier.padding(top = 6.dp)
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
                            val included = groupMembers.filter { equalIncludedMap[it] == true }
                            if (included.isEmpty()) {
                                errorMessage = "Select at least one member sharing this expense"
                                return@Button
                            }
                            included.forEach { member ->
                                finalShares[member] = 1.0
                            }
                        }

                        SplitType.SHARES -> {
                            val included = groupMembers.filter { weightedIncludedMap[it] == true }
                            if (included.isEmpty()) {
                                errorMessage = "Select at least one member sharing this expense"
                                return@Button
                            }
                            included.forEach { member ->
                                val weight = weightedSharesMap[member]?.toDoubleOrNull() ?: 1.0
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

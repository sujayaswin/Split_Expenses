package com.example.split_expenses.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.split_expenses.data.model.Currency
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettlementDialog(
    groupMembers: List<String>,
    currency: Currency,
    prefilledPayer: String,
    prefilledReceiver: String,
    prefilledAmount: Double,
    onDismiss: () -> Unit,
    onSave: (payer: String, receiver: String, amount: Double) -> Unit
) {
    var payer by remember {
        mutableStateOf(prefilledPayer.ifBlank { groupMembers.firstOrNull() ?: "" })
    }
    var receiver by remember {
        mutableStateOf(prefilledReceiver.ifBlank { groupMembers.getOrNull(1) ?: groupMembers.firstOrNull() ?: "" })
    }
    var amountText by remember {
        mutableStateOf(if (prefilledAmount > 0) String.format(Locale.US, "%.2f", prefilledAmount) else "")
    }

    var payerExpanded by remember { mutableStateOf(false) }
    var receiverExpanded by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Record Payment / Settlement")
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Record a settlement payment between group members:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(12.dp))

                // Payer Dropdown
                ExposedDropdownMenuBox(
                    expanded = payerExpanded,
                    onExpandedChange = { payerExpanded = !payerExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = payer,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Payer (Who paid)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = payerExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = payerExpanded,
                        onDismissRequest = { payerExpanded = false }
                    ) {
                        groupMembers.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member) },
                                onClick = {
                                    payer = member
                                    payerExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Receiver Dropdown
                ExposedDropdownMenuBox(
                    expanded = receiverExpanded,
                    onExpandedChange = { receiverExpanded = !receiverExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = receiver,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Receiver (Who got paid)") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = receiverExpanded) },
                        colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                        modifier = Modifier
                            .menuAnchor()
                            .fillMaxWidth()
                    )

                    ExposedDropdownMenu(
                        expanded = receiverExpanded,
                        onDismissRequest = { receiverExpanded = false }
                    ) {
                        groupMembers.forEach { member ->
                            DropdownMenuItem(
                                text = { Text(member) },
                                onClick = {
                                    receiver = member
                                    receiverExpanded = false
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = {
                        amountText = it
                        if (errorMessage != null) errorMessage = null
                    },
                    label = { Text("Settlement Amount (${currency.symbol})*") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorMessage != null) {
                    Text(
                        text = errorMessage ?: "",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (payer == receiver) {
                        errorMessage = "Payer and receiver must be different members"
                        return@Button
                    }
                    val parsed = amountText.toDoubleOrNull()
                    if (parsed == null || parsed <= 0) {
                        errorMessage = "Please enter a valid amount"
                        return@Button
                    }
                    onSave(payer, receiver, parsed)
                }
            ) {
                Text("Mark as Settled")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

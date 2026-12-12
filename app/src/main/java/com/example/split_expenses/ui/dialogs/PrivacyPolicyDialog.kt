package com.example.split_expenses.ui.dialogs

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

@Composable
fun PrivacyPolicyDialog(
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Privacy Policy", fontWeight = FontWeight.Bold)
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(vertical = 4.dp)
            ) {
                Text(
                    text = "Your Privacy Matters",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = """
                        Split Expenses is committed to protecting your privacy.
                        
                        1. Local Data Storage:
                        All your group names, member lists, expenses, splits, settlements, and preferences are stored 100% locally on your device.
                        
                        2. No Cloud Tracking or Analytics:
                        We do not collect, upload, share, or sell any of your personal or financial data to external servers, cloud providers, or third parties.
                        
                        3. File Export & Permissions:
                        Exported PDF and CSV reports are generated locally on your device and shared only when you explicitly choose to share them using Android's native share feature.
                        
                        4. Data Control:
                        You have complete ownership over your data. Deleting a group or clearing app data completely removes all associated records from your device.
                        
                        Last updated: 2025
                    """.trimIndent(),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

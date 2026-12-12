package com.example.split_expenses.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.split_expenses.data.model.Currency
import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.Group
import com.example.split_expenses.data.model.Settlement
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ReportExporter {

    private val dateFormat = SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault())
    private val fileDateFormat = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault())

    fun exportPdf(
        context: Context,
        group: Group,
        expenses: List<Expense>,
        settlements: List<Settlement>,
        currency: Currency
    ) {
        val pdfDocument = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create() // A4 Size
        var page = pdfDocument.startPage(pageInfo)
        var canvas = page.canvas

        val paint = Paint().apply {
            color = Color.BLACK
            textSize = 12f
            isAntiAlias = true
        }

        val titlePaint = Paint().apply {
            color = Color.rgb(24, 90, 157)
            textSize = 20f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val headerPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 14f
            isFakeBoldText = true
            isAntiAlias = true
        }

        val subHeaderPaint = Paint().apply {
            color = Color.rgb(40, 40, 40)
            textSize = 11f
            isAntiAlias = true
        }

        var y = 40f
        val marginX = 30f

        // Draw Title & Header
        canvas.drawText("Split Expenses Report", marginX, y, titlePaint)
        y += 24f
        canvas.drawText("Group: ${group.name}", marginX, y, headerPaint)
        y += 18f
        if (group.description.isNotBlank()) {
            canvas.drawText("Description: ${group.description}", marginX, y, subHeaderPaint)
            y += 16f
        }
        canvas.drawText("Generated: ${dateFormat.format(Date())} | Currency: ${currency.name} (${currency.symbol})", marginX, y, subHeaderPaint)
        y += 24f

        // Divider Line
        val linePaint = Paint().apply {
            color = Color.LTGRAY
            strokeWidth = 1f
        }
        canvas.drawLine(marginX, y, pageInfo.pageWidth - marginX, y, linePaint)
        y += 20f

        // Section 1: Expenses Log
        canvas.drawText("1. Expense History", marginX, y, headerPaint)
        y += 18f

        val summaries = SettlementCalculator.computeMemberSummaries(group.members, expenses, settlements)
        val optimalSettlements = SettlementCalculator.calculateOptimalSettlements(summaries)

        val tableHeaderPaint = Paint().apply {
            color = Color.BLACK
            textSize = 10f
            isFakeBoldText = true
        }

        val tableContentPaint = Paint().apply {
            color = Color.DKGRAY
            textSize = 9f
        }

        // Table headers: Date | Title | Paid By | Shared By | Amount
        canvas.drawText("Date", marginX, y, tableHeaderPaint)
        canvas.drawText("Title", marginX + 90f, y, tableHeaderPaint)
        canvas.drawText("Paid By", marginX + 230f, y, tableHeaderPaint)
        canvas.drawText("Shared By", marginX + 330f, y, tableHeaderPaint)
        canvas.drawText("Amount", pageInfo.pageWidth - marginX - 60f, y, tableHeaderPaint)
        y += 12f
        canvas.drawLine(marginX, y, pageInfo.pageWidth - marginX, y, linePaint)
        y += 14f

        if (expenses.isEmpty()) {
            canvas.drawText("No expenses recorded yet.", marginX, y, tableContentPaint)
            y += 18f
        } else {
            for (expense in expenses) {
                if (y > 780f) {
                    pdfDocument.finishPage(page)
                    page = pdfDocument.startPage(pageInfo)
                    canvas = page.canvas
                    y = 40f
                }

                val dateStr = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(expense.dateMillis))
                val sharedByMembers = group.members.filter {
                    SettlementCalculator.calculateMemberShareForExpense(expense, it, group.members) > 0
                }.joinToString(", ")

                val titleTruncated = if (expense.title.length > 22) expense.title.take(20) + ".." else expense.title
                val paidByTruncated = if (expense.paidByMember.length > 14) expense.paidByMember.take(12) + ".." else expense.paidByMember
                val sharedTruncated = if (sharedByMembers.length > 24) sharedByMembers.take(22) + ".." else sharedByMembers

                canvas.drawText(dateStr, marginX, y, tableContentPaint)
                canvas.drawText(titleTruncated, marginX + 90f, y, tableContentPaint)
                canvas.drawText(paidByTruncated, marginX + 230f, y, tableContentPaint)
                canvas.drawText(sharedTruncated, marginX + 330f, y, tableContentPaint)
                canvas.drawText("${currency.symbol}${String.format(Locale.US, "%.2f", expense.totalAmount)}", pageInfo.pageWidth - marginX - 60f, y, tableContentPaint)

                y += 16f
            }
        }

        y += 10f
        canvas.drawLine(marginX, y, pageInfo.pageWidth - marginX, y, linePaint)
        y += 20f

        // Section 2: Member Balances Summary
        if (y > 700f) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            y = 40f
        }

        canvas.drawText("2. Member Balances", marginX, y, headerPaint)
        y += 18f

        canvas.drawText("Member", marginX, y, tableHeaderPaint)
        canvas.drawText("Total Paid", marginX + 160f, y, tableHeaderPaint)
        canvas.drawText("Total Share", marginX + 280f, y, tableHeaderPaint)
        canvas.drawText("Net Balance", pageInfo.pageWidth - marginX - 80f, y, tableHeaderPaint)
        y += 12f
        canvas.drawLine(marginX, y, pageInfo.pageWidth - marginX, y, linePaint)
        y += 14f

        for (summary in summaries) {
            val netStr = if (summary.netBalance >= 0) {
                "+${currency.symbol}${String.format(Locale.US, "%.2f", summary.netBalance)} (Gets back)"
            } else {
                "-${currency.symbol}${String.format(Locale.US, "%.2f", -summary.netBalance)} (Owes)"
            }

            canvas.drawText(summary.memberName, marginX, y, tableContentPaint)
            canvas.drawText("${currency.symbol}${String.format(Locale.US, "%.2f", summary.totalPaid)}", marginX + 160f, y, tableContentPaint)
            canvas.drawText("${currency.symbol}${String.format(Locale.US, "%.2f", summary.totalShare)}", marginX + 280f, y, tableContentPaint)
            canvas.drawText(netStr, pageInfo.pageWidth - marginX - 120f, y, tableContentPaint)
            y += 16f
        }

        y += 10f
        canvas.drawLine(marginX, y, pageInfo.pageWidth - marginX, y, linePaint)
        y += 20f

        // Section 3: Recommended Settlements
        if (y > 700f) {
            pdfDocument.finishPage(page)
            page = pdfDocument.startPage(pageInfo)
            canvas = page.canvas
            y = 40f
        }

        canvas.drawText("3. Settlement Summary (Who Pays Whom)", marginX, y, headerPaint)
        y += 18f

        if (optimalSettlements.isEmpty()) {
            canvas.drawText("All balances are completely settled!", marginX, y, tableContentPaint)
            y += 18f
        } else {
            for (opt in optimalSettlements) {
                val text = "${opt.payer} should pay ${opt.receiver} -> ${currency.symbol}${String.format(Locale.US, "%.2f", opt.amount)}"
                canvas.drawText(text, marginX, y, tableContentPaint)
                y += 16f
            }
        }

        // Recorded Manual Settlements
        if (settlements.isNotEmpty()) {
            y += 10f
            canvas.drawText("Recorded Settlements:", marginX, y, tableHeaderPaint)
            y += 16f
            for (set in settlements) {
                val statusStr = if (set.isSettled) "[Settled]" else "[Pending]"
                val setDate = SimpleDateFormat("dd/MM/yy", Locale.getDefault()).format(Date(set.dateMillis))
                val setLine = "$setDate - ${set.payerMember} paid ${set.receiverMember} ${currency.symbol}${String.format(Locale.US, "%.2f", set.amount)} $statusStr"
                canvas.drawText(setLine, marginX, y, tableContentPaint)
                y += 16f
            }
        }

        pdfDocument.finishPage(page)

        val fileName = "Report_${group.name.replace("\\s+".toRegex(), "_")}_${fileDateFormat.format(Date())}.pdf"
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)

        try {
            FileOutputStream(file).use { out ->
                pdfDocument.writeTo(out)
            }
            pdfDocument.close()
            shareFile(context, file, "application/pdf")
        } catch (e: Exception) {
            e.printStackTrace()
            pdfDocument.close()
        }
    }

    fun exportCsv(
        context: Context,
        group: Group,
        expenses: List<Expense>,
        settlements: List<Settlement>,
        currency: Currency
    ) {
        val summaries = SettlementCalculator.computeMemberSummaries(group.members, expenses, settlements)
        val optimalSettlements = SettlementCalculator.calculateOptimalSettlements(summaries)

        val csvBuilder = StringBuilder()
        csvBuilder.append("SPLIT EXPENSES REPORT\n")
        csvBuilder.append("Group Name,\"${group.name}\"\n")
        csvBuilder.append("Description,\"${group.description}\"\n")
        csvBuilder.append("Currency,\"${currency.name} (${currency.symbol})\"\n")
        csvBuilder.append("Generated Date,\"${dateFormat.format(Date())}\"\n\n")

        // Expenses Table
        csvBuilder.append("1. EXPENSES HISTORY\n")
        csvBuilder.append("Date,Title,Paid By,Split Type,Total Amount,Shared By Members\n")
        for (expense in expenses) {
            val dateStr = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(expense.dateMillis))
            val sharedByMembers = group.members.filter {
                SettlementCalculator.calculateMemberShareForExpense(expense, it, group.members) > 0
            }.joinToString("; ")

            csvBuilder.append("\"$dateStr\",")
            csvBuilder.append("\"${expense.title.replace("\"", "\"\"")}\",")
            csvBuilder.append("\"${expense.paidByMember}\",")
            csvBuilder.append("\"${expense.splitType.name}\",")
            csvBuilder.append("${expense.totalAmount},")
            csvBuilder.append("\"$sharedByMembers\"\n")
        }
        csvBuilder.append("\n")

        // Member Balances Table
        csvBuilder.append("2. MEMBER BALANCES\n")
        csvBuilder.append("Member,Total Paid (${currency.symbol}),Total Share (${currency.symbol}),Net Balance (${currency.symbol}),Status\n")
        for (summary in summaries) {
            val status = if (summary.netBalance >= 0) "Gets Back" else "Owes"
            csvBuilder.append("\"${summary.memberName}\",")
            csvBuilder.append("${String.format(Locale.US, "%.2f", summary.totalPaid)},")
            csvBuilder.append("${String.format(Locale.US, "%.2f", summary.totalShare)},")
            csvBuilder.append("${String.format(Locale.US, "%.2f", summary.netBalance)},")
            csvBuilder.append("\"$status\"\n")
        }
        csvBuilder.append("\n")

        // Settlement Summary Table
        csvBuilder.append("3. SETTLEMENT SUMMARY (OPTIMAL SETTLEMENTS)\n")
        csvBuilder.append("Payer,Receiver,Amount (${currency.symbol})\n")
        if (optimalSettlements.isEmpty()) {
            csvBuilder.append("All balances are settled,,0.00\n")
        } else {
            for (opt in optimalSettlements) {
                csvBuilder.append("\"${opt.payer}\",\"${opt.receiver}\",${String.format(Locale.US, "%.2f", opt.amount)}\n")
            }
        }
        csvBuilder.append("\n")

        // Recorded Manual Settlements
        if (settlements.isNotEmpty()) {
            csvBuilder.append("4. RECORDED SETTLEMENTS\n")
            csvBuilder.append("Date,Payer,Receiver,Amount (${currency.symbol}),Status\n")
            for (set in settlements) {
                val setDate = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(set.dateMillis))
                val status = if (set.isSettled) "Settled" else "Pending"
                csvBuilder.append("\"$setDate\",\"${set.payerMember}\",\"${set.receiverMember}\",${String.format(Locale.US, "%.2f", set.amount)},\"$status\"\n")
            }
        }

        val fileName = "Report_${group.name.replace("\\s+".toRegex(), "_")}_${fileDateFormat.format(Date())}.csv"
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(exportDir, fileName)

        try {
            FileOutputStream(file).use { out ->
                out.write(csvBuilder.toString().toByteArray(Charsets.UTF_8))
            }
            shareFile(context, file, "text/csv")
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun shareFile(context: Context, file: File, mimeType: String) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Split Expenses Report - ${file.name}")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooserIntent = Intent.createChooser(intent, "Share Report via")
        chooserIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooserIntent)
    }
}

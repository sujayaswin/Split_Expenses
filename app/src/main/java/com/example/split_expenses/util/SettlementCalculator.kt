package com.example.split_expenses.util

import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.Settlement
import com.example.split_expenses.data.model.SplitType
import kotlin.math.abs
import kotlin.math.min

data class MemberSummary(
    val memberName: String,
    val totalPaid: Double,
    val totalShare: Double,
    val netBalance: Double
)

data class SuggestedSettlement(
    val payer: String,
    val receiver: String,
    val amount: Double
)

data class ExpenseMemberBreakdown(
    val expense: Expense,
    val paidByMe: Double,
    val myShare: Double,
    val netImpact: Double
)

object SettlementCalculator {

    fun calculateMemberShareForExpense(expense: Expense, memberName: String, allGroupMembers: List<String>): Double {
        val sharesMap = expense.shares
        val activeMembers = if (sharesMap.isNotEmpty()) sharesMap.keys.toList() else allGroupMembers
        if (!activeMembers.contains(memberName)) return 0.0

        return when (expense.splitType) {
            SplitType.EQUAL, SplitType.SHARES -> {
                val totalWeight = activeMembers.sumOf { sharesMap[it] ?: 1.0 }
                if (totalWeight <= 0) 0.0
                else {
                    val myWeight = sharesMap[memberName] ?: 1.0
                    expense.totalAmount * (myWeight / totalWeight)
                }
            }
            SplitType.EXACT -> {
                sharesMap[memberName] ?: 0.0
            }
            SplitType.PERCENTAGE -> {
                val pct = sharesMap[memberName] ?: 0.0
                expense.totalAmount * (pct / 100.0)
            }
        }
    }

    fun computeMemberSummaries(
        members: List<String>,
        expenses: List<Expense>,
        settlements: List<Settlement>
    ): List<MemberSummary> {
        val totalPaidMap = members.associateWith { 0.0 }.toMutableMap()
        val totalShareMap = members.associateWith { 0.0 }.toMutableMap()
        val settlementAdjustmentMap = members.associateWith { 0.0 }.toMutableMap()

        for (expense in expenses) {
            val paidBy = expense.paidByMember
            if (totalPaidMap.containsKey(paidBy)) {
                totalPaidMap[paidBy] = (totalPaidMap[paidBy] ?: 0.0) + expense.totalAmount
            } else {
                totalPaidMap[paidBy] = expense.totalAmount
            }

            for (member in members) {
                val share = calculateMemberShareForExpense(expense, member, members)
                totalShareMap[member] = (totalShareMap[member] ?: 0.0) + share
            }
        }

        for (settlement in settlements) {
            if (settlement.isSettled) {
                val payer = settlement.payerMember
                val receiver = settlement.receiverMember
                val amt = settlement.amount

                settlementAdjustmentMap[payer] = (settlementAdjustmentMap[payer] ?: 0.0) + amt
                settlementAdjustmentMap[receiver] = (settlementAdjustmentMap[receiver] ?: 0.0) - amt
            }
        }

        return members.map { member ->
            val paid = totalPaidMap[member] ?: 0.0
            val share = totalShareMap[member] ?: 0.0
            val settlementAdj = settlementAdjustmentMap[member] ?: 0.0
            val netBalance = (paid - share) + settlementAdj
            MemberSummary(
                memberName = member,
                totalPaid = paid,
                totalShare = share,
                netBalance = netBalance
            )
        }
    }

    fun calculateOptimalSettlements(summaries: List<MemberSummary>): List<SuggestedSettlement> {
        class PersonBalance(val name: String, var balance: Double)

        val creditors = mutableListOf<PersonBalance>()
        val debtors = mutableListOf<PersonBalance>()

        for (summary in summaries) {
            val bal = summary.netBalance
            if (bal > 0.01) {
                creditors.add(PersonBalance(summary.memberName, bal))
            } else if (bal < -0.01) {
                debtors.add(PersonBalance(summary.memberName, abs(bal)))
            }
        }

        creditors.sortByDescending { it.balance }
        debtors.sortByDescending { it.balance }

        val results = mutableListOf<SuggestedSettlement>()
        var i = 0
        var j = 0

        while (i < debtors.size && j < creditors.size) {
            val debtor = debtors[i]
            val creditor = creditors[j]

            val settleAmount = min(debtor.balance, creditor.balance)
            if (settleAmount > 0.01) {
                results.add(
                    SuggestedSettlement(
                        payer = debtor.name,
                        receiver = creditor.name,
                        amount = settleAmount
                    )
                )
            }

            debtor.balance -= settleAmount
            creditor.balance -= settleAmount

            if (debtor.balance <= 0.01) i++
            if (creditor.balance <= 0.01) j++
        }

        return results
    }

    fun getMemberExpenseBreakdown(
        memberName: String,
        groupMembers: List<String>,
        expenses: List<Expense>
    ): List<ExpenseMemberBreakdown> {
        return expenses.mapNotNull { expense ->
            val paidByMe = if (expense.paidByMember == memberName) expense.totalAmount else 0.0
            val myShare = calculateMemberShareForExpense(expense, memberName, groupMembers)

            if (paidByMe > 0.0 || myShare > 0.0) {
                ExpenseMemberBreakdown(
                    expense = expense,
                    paidByMe = paidByMe,
                    myShare = myShare,
                    netImpact = paidByMe - myShare
                )
            } else {
                null
            }
        }
    }
}

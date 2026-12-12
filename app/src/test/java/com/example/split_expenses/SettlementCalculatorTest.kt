package com.example.split_expenses

import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.Settlement
import com.example.split_expenses.data.model.SplitType
import com.example.split_expenses.util.SettlementCalculator
import org.junit.Assert.assertEquals
import org.junit.Test

class SettlementCalculatorTest {

    @Test
    fun testEqualSplitCalculation() {
        val members = listOf("Alice", "Bob", "Charlie")
        val expense = Expense(
            id = 1,
            groupId = 1,
            title = "Dinner",
            totalAmount = 300.0,
            dateMillis = System.currentTimeMillis(),
            paidByMember = "Alice",
            splitType = SplitType.EQUAL,
            shares = mapOf("Alice" to 1.0, "Bob" to 1.0, "Charlie" to 1.0)
        )

        val summaries = SettlementCalculator.computeMemberSummaries(members, listOf(expense), emptyList())
        val alice = summaries.find { it.memberName == "Alice" }!!
        val bob = summaries.find { it.memberName == "Bob" }!!

        assertEquals(300.0, alice.totalPaid, 0.01)
        assertEquals(100.0, alice.totalShare, 0.01)
        assertEquals(200.0, alice.netBalance, 0.01) // Gets back 200

        assertEquals(0.0, bob.totalPaid, 0.01)
        assertEquals(100.0, bob.totalShare, 0.01)
        assertEquals(-100.0, bob.netBalance, 0.01) // Owes 100
    }

    @Test
    fun testOptimalSettlements() {
        val members = listOf("Alice", "Bob", "Charlie")
        val expense = Expense(
            id = 1,
            groupId = 1,
            title = "Hotel",
            totalAmount = 300.0,
            dateMillis = System.currentTimeMillis(),
            paidByMember = "Alice",
            splitType = SplitType.EQUAL,
            shares = mapOf("Alice" to 1.0, "Bob" to 1.0, "Charlie" to 1.0)
        )

        val summaries = SettlementCalculator.computeMemberSummaries(members, listOf(expense), emptyList())
        val settlements = SettlementCalculator.calculateOptimalSettlements(summaries)

        assertEquals(2, settlements.size)
        // Bob pays Alice 100, Charlie pays Alice 100
        val totalToAlice = settlements.filter { it.receiver == "Alice" }.sumOf { it.amount }
        assertEquals(200.0, totalToAlice, 0.01)
    }

    @Test
    fun testMarkAsSettledImpact() {
        val members = listOf("Alice", "Bob")
        val expense = Expense(
            id = 1,
            groupId = 1,
            title = "Lunch",
            totalAmount = 100.0,
            dateMillis = System.currentTimeMillis(),
            paidByMember = "Alice",
            splitType = SplitType.EQUAL,
            shares = mapOf("Alice" to 1.0, "Bob" to 1.0)
        )

        val settlement = Settlement(
            id = 1,
            groupId = 1,
            payerMember = "Bob",
            receiverMember = "Alice",
            amount = 50.0,
            dateMillis = System.currentTimeMillis(),
            isSettled = true
        )

        val summaries = SettlementCalculator.computeMemberSummaries(members, listOf(expense), listOf(settlement))
        val alice = summaries.find { it.memberName == "Alice" }!!
        val bob = summaries.find { it.memberName == "Bob" }!!

        assertEquals(0.0, alice.netBalance, 0.01)
        assertEquals(0.0, bob.netBalance, 0.01)
    }
}

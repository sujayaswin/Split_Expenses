package com.example.split_expenses.data.repository

import com.example.split_expenses.data.local.AppDatabase
import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.ExpenseEntity
import com.example.split_expenses.data.model.Group
import com.example.split_expenses.data.model.GroupEntity
import com.example.split_expenses.data.model.Settlement
import com.example.split_expenses.data.model.SettlementEntity
import com.example.split_expenses.data.model.SplitType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ExpenseRepository(private val db: AppDatabase) {
    private val groupDao = db.groupDao()
    private val expenseDao = db.expenseDao()
    private val settlementDao = db.settlementDao()

    val allGroups: Flow<List<Group>> = groupDao.getAllGroups().map { list ->
        list.map { it.toDomain() }
    }

    fun getGroup(groupId: Long): Flow<Group?> = groupDao.getGroupById(groupId).map { it?.toDomain() }

    suspend fun getGroupDirect(groupId: Long): Group? = groupDao.getGroupByIdDirect(groupId)?.toDomain()

    suspend fun insertGroup(name: String, description: String, members: List<String>): Long {
        val entity = GroupEntity(
            name = name,
            description = description,
            membersJson = GroupEntity.createMembersJson(members)
        )
        return groupDao.insertGroup(entity)
    }

    suspend fun updateGroup(id: Long, name: String, description: String, members: List<String>) {
        val existing = groupDao.getGroupByIdDirect(id) ?: return
        val updated = existing.copy(
            name = name,
            description = description,
            membersJson = GroupEntity.createMembersJson(members)
        )
        groupDao.updateGroup(updated)
    }

    suspend fun deleteGroup(groupId: Long) {
        val existing = groupDao.getGroupByIdDirect(groupId) ?: return
        expenseDao.deleteExpensesByGroupId(groupId)
        settlementDao.deleteSettlementsByGroupId(groupId)
        groupDao.deleteGroup(existing)
    }

    fun getExpensesForGroup(groupId: Long): Flow<List<Expense>> =
        expenseDao.getExpensesForGroup(groupId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun getExpensesForGroupDirect(groupId: Long): List<Expense> =
        expenseDao.getExpensesForGroupDirect(groupId).map { it.toDomain() }

    suspend fun insertExpense(
        groupId: Long,
        title: String,
        totalAmount: Double,
        dateMillis: Long,
        paidByMember: String,
        splitType: SplitType,
        shares: Map<String, Double>
    ): Long {
        val entity = ExpenseEntity(
            groupId = groupId,
            title = title,
            totalAmount = totalAmount,
            dateMillis = dateMillis,
            paidByMember = paidByMember,
            splitType = splitType.name,
            sharesJson = ExpenseEntity.createSharesJson(shares)
        )
        return expenseDao.insertExpense(entity)
    }

    suspend fun updateExpense(
        id: Long,
        groupId: Long,
        title: String,
        totalAmount: Double,
        dateMillis: Long,
        paidByMember: String,
        splitType: SplitType,
        shares: Map<String, Double>
    ) {
        val entity = ExpenseEntity(
            id = id,
            groupId = groupId,
            title = title,
            totalAmount = totalAmount,
            dateMillis = dateMillis,
            paidByMember = paidByMember,
            splitType = splitType.name,
            sharesJson = ExpenseEntity.createSharesJson(shares)
        )
        expenseDao.updateExpense(entity)
    }

    suspend fun deleteExpense(expense: Expense) {
        val entity = ExpenseEntity(
            id = expense.id,
            groupId = expense.groupId,
            title = expense.title,
            totalAmount = expense.totalAmount,
            dateMillis = expense.dateMillis,
            paidByMember = expense.paidByMember,
            splitType = expense.splitType.name,
            sharesJson = ExpenseEntity.createSharesJson(expense.shares)
        )
        expenseDao.deleteExpense(entity)
    }

    fun getSettlementsForGroup(groupId: Long): Flow<List<Settlement>> =
        settlementDao.getSettlementsForGroup(groupId).map { list ->
            list.map { it.toDomain() }
        }

    suspend fun getSettlementsForGroupDirect(groupId: Long): List<Settlement> =
        settlementDao.getSettlementsForGroupDirect(groupId).map { it.toDomain() }

    suspend fun insertSettlement(
        groupId: Long,
        payerMember: String,
        receiverMember: String,
        amount: Double,
        dateMillis: Long = System.currentTimeMillis(),
        isSettled: Boolean = true
    ): Long {
        val entity = SettlementEntity(
            groupId = groupId,
            payerMember = payerMember,
            receiverMember = receiverMember,
            amount = amount,
            dateMillis = dateMillis,
            isSettled = isSettled
        )
        return settlementDao.insertSettlement(entity)
    }

    suspend fun deleteSettlement(settlement: Settlement) {
        val entity = SettlementEntity(
            id = settlement.id,
            groupId = settlement.groupId,
            payerMember = settlement.payerMember,
            receiverMember = settlement.receiverMember,
            amount = settlement.amount,
            dateMillis = settlement.dateMillis,
            isSettled = settlement.isSettled
        )
        settlementDao.deleteSettlement(entity)
    }

    private fun GroupEntity.toDomain() = Group(
        id = id,
        name = name,
        description = description,
        members = getMembersList(),
        createdAt = createdAt
    )

    private fun ExpenseEntity.toDomain() = Expense(
        id = id,
        groupId = groupId,
        title = title,
        totalAmount = totalAmount,
        dateMillis = dateMillis,
        paidByMember = paidByMember,
        splitType = try { SplitType.valueOf(splitType) } catch (e: Exception) { SplitType.EQUAL },
        shares = getSharesMap()
    )

    private fun SettlementEntity.toDomain() = Settlement(
        id = id,
        groupId = groupId,
        payerMember = payerMember,
        receiverMember = receiverMember,
        amount = amount,
        dateMillis = dateMillis,
        isSettled = isSettled
    )
}

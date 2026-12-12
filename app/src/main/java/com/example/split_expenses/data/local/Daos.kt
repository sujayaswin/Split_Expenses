package com.example.split_expenses.data.local

import android.content.ContentValues
import android.database.Cursor
import com.example.split_expenses.data.model.ExpenseEntity
import com.example.split_expenses.data.model.GroupEntity
import com.example.split_expenses.data.model.SettlementEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

interface GroupDao {
    fun getAllGroups(): Flow<List<GroupEntity>>
    fun getGroupById(groupId: Long): Flow<GroupEntity?>
    suspend fun getGroupByIdDirect(groupId: Long): GroupEntity?
    suspend fun insertGroup(group: GroupEntity): Long
    suspend fun updateGroup(group: GroupEntity)
    suspend fun deleteGroup(group: GroupEntity)
}

interface ExpenseDao {
    fun getExpensesForGroup(groupId: Long): Flow<List<ExpenseEntity>>
    suspend fun getExpensesForGroupDirect(groupId: Long): List<ExpenseEntity>
    fun getExpenseById(expenseId: Long): Flow<ExpenseEntity?>
    suspend fun insertExpense(expense: ExpenseEntity): Long
    suspend fun updateExpense(expense: ExpenseEntity)
    suspend fun deleteExpense(expense: ExpenseEntity)
    suspend fun deleteExpensesByGroupId(groupId: Long)
}

interface SettlementDao {
    fun getSettlementsForGroup(groupId: Long): Flow<List<SettlementEntity>>
    suspend fun getSettlementsForGroupDirect(groupId: Long): List<SettlementEntity>
    suspend fun insertSettlement(settlement: SettlementEntity): Long
    suspend fun updateSettlement(settlement: SettlementEntity)
    suspend fun deleteSettlement(settlement: SettlementEntity)
    suspend fun deleteSettlementsByGroupId(groupId: Long)
}

class GroupDaoImpl(private val dbHelper: AppDatabase) : GroupDao {
    private val groupsFlow = MutableStateFlow<List<GroupEntity>>(emptyList())

    init {
        refreshGroups()
    }

    private fun refreshGroups() {
        val list = queryAllGroups()
        groupsFlow.value = list
    }

    private fun queryAllGroups(): List<GroupEntity> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query("groups", null, null, null, null, null, "createdAt DESC")
        val list = mutableListOf<GroupEntity>()
        cursor.use { c ->
            val idIdx = c.getColumnIndexOrThrow("id")
            val nameIdx = c.getColumnIndexOrThrow("name")
            val descIdx = c.getColumnIndexOrThrow("description")
            val membersIdx = c.getColumnIndexOrThrow("membersJson")
            val dateIdx = c.getColumnIndexOrThrow("createdAt")

            while (c.moveToNext()) {
                list.add(
                    GroupEntity(
                        id = c.getLong(idIdx),
                        name = c.getString(nameIdx),
                        description = c.getString(descIdx),
                        membersJson = c.getString(membersIdx),
                        createdAt = c.getLong(dateIdx)
                    )
                )
            }
        }
        return list
    }

    override fun getAllGroups(): Flow<List<GroupEntity>> = groupsFlow.asStateFlow()

    override fun getGroupById(groupId: Long): Flow<GroupEntity?> {
        val flow = MutableStateFlow<GroupEntity?>(null)
        flow.value = queryGroupById(groupId)
        return flow.asStateFlow()
    }

    override suspend fun getGroupByIdDirect(groupId: Long): GroupEntity? = withContext(Dispatchers.IO) {
        queryGroupById(groupId)
    }

    private fun queryGroupById(groupId: Long): GroupEntity? {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query("groups", null, "id = ?", arrayOf(groupId.toString()), null, null, null)
        cursor.use { c ->
            if (c.moveToFirst()) {
                val idIdx = c.getColumnIndexOrThrow("id")
                val nameIdx = c.getColumnIndexOrThrow("name")
                val descIdx = c.getColumnIndexOrThrow("description")
                val membersIdx = c.getColumnIndexOrThrow("membersJson")
                val dateIdx = c.getColumnIndexOrThrow("createdAt")

                return GroupEntity(
                    id = c.getLong(idIdx),
                    name = c.getString(nameIdx),
                    description = c.getString(descIdx),
                    membersJson = c.getString(membersIdx),
                    createdAt = c.getLong(dateIdx)
                )
            }
        }
        return null
    }

    override suspend fun insertGroup(group: GroupEntity): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", group.name)
            put("description", group.description)
            put("membersJson", group.membersJson)
            put("createdAt", group.createdAt)
        }
        val insertedId = db.insert("groups", null, values)
        refreshGroups()
        return@withContext insertedId
    }

    override suspend fun updateGroup(group: GroupEntity): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("name", group.name)
            put("description", group.description)
            put("membersJson", group.membersJson)
        }
        db.update("groups", values, "id = ?", arrayOf(group.id.toString()))
        refreshGroups()
    }

    override suspend fun deleteGroup(group: GroupEntity): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.delete("groups", "id = ?", arrayOf(group.id.toString()))
        refreshGroups()
    }
}

class ExpenseDaoImpl(private val dbHelper: AppDatabase) : ExpenseDao {
    private val expensesFlowMap = mutableMapOf<Long, MutableStateFlow<List<ExpenseEntity>>>()

    private fun getFlowForGroup(groupId: Long): MutableStateFlow<List<ExpenseEntity>> {
        return expensesFlowMap.getOrPut(groupId) {
            MutableStateFlow(queryExpensesForGroup(groupId))
        }
    }

    private fun refreshExpenses(groupId: Long) {
        val list = queryExpensesForGroup(groupId)
        getFlowForGroup(groupId).value = list
    }

    private fun queryExpensesForGroup(groupId: Long): List<ExpenseEntity> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query("expenses", null, "groupId = ?", arrayOf(groupId.toString()), null, null, "dateMillis DESC")
        val list = mutableListOf<ExpenseEntity>()
        cursor.use { c ->
            val idIdx = c.getColumnIndexOrThrow("id")
            val groupIdIdx = c.getColumnIndexOrThrow("groupId")
            val titleIdx = c.getColumnIndexOrThrow("title")
            val amountIdx = c.getColumnIndexOrThrow("totalAmount")
            val dateIdx = c.getColumnIndexOrThrow("dateMillis")
            val paidByIdx = c.getColumnIndexOrThrow("paidByMember")
            val splitTypeIdx = c.getColumnIndexOrThrow("splitType")
            val sharesIdx = c.getColumnIndexOrThrow("sharesJson")

            while (c.moveToNext()) {
                list.add(
                    ExpenseEntity(
                        id = c.getLong(idIdx),
                        groupId = c.getLong(groupIdIdx),
                        title = c.getString(titleIdx),
                        totalAmount = c.getDouble(amountIdx),
                        dateMillis = c.getLong(dateIdx),
                        paidByMember = c.getString(paidByIdx),
                        splitType = c.getString(splitTypeIdx),
                        sharesJson = c.getString(sharesIdx)
                    )
                )
            }
        }
        return list
    }

    override fun getExpensesForGroup(groupId: Long): Flow<List<ExpenseEntity>> {
        refreshExpenses(groupId)
        return getFlowForGroup(groupId).asStateFlow()
    }

    override suspend fun getExpensesForGroupDirect(groupId: Long): List<ExpenseEntity> = withContext(Dispatchers.IO) {
        queryExpensesForGroup(groupId)
    }

    override fun getExpenseById(expenseId: Long): Flow<ExpenseEntity?> {
        val flow = MutableStateFlow<ExpenseEntity?>(null)
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query("expenses", null, "id = ?", arrayOf(expenseId.toString()), null, null, null)
        cursor.use { c ->
            if (c.moveToFirst()) {
                val idIdx = c.getColumnIndexOrThrow("id")
                val groupIdIdx = c.getColumnIndexOrThrow("groupId")
                val titleIdx = c.getColumnIndexOrThrow("title")
                val amountIdx = c.getColumnIndexOrThrow("totalAmount")
                val dateIdx = c.getColumnIndexOrThrow("dateMillis")
                val paidByIdx = c.getColumnIndexOrThrow("paidByMember")
                val splitTypeIdx = c.getColumnIndexOrThrow("splitType")
                val sharesIdx = c.getColumnIndexOrThrow("sharesJson")

                flow.value = ExpenseEntity(
                    id = c.getLong(idIdx),
                    groupId = c.getLong(groupIdIdx),
                    title = c.getString(titleIdx),
                    totalAmount = c.getDouble(amountIdx),
                    dateMillis = c.getLong(dateIdx),
                    paidByMember = c.getString(paidByIdx),
                    splitType = c.getString(splitTypeIdx),
                    sharesJson = c.getString(sharesIdx)
                )
            }
        }
        return flow.asStateFlow()
    }

    override suspend fun insertExpense(expense: ExpenseEntity): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("groupId", expense.groupId)
            put("title", expense.title)
            put("totalAmount", expense.totalAmount)
            put("dateMillis", expense.dateMillis)
            put("paidByMember", expense.paidByMember)
            put("splitType", expense.splitType)
            put("sharesJson", expense.sharesJson)
        }
        val insertedId = db.insert("expenses", null, values)
        refreshExpenses(expense.groupId)
        return@withContext insertedId
    }

    override suspend fun updateExpense(expense: ExpenseEntity): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("title", expense.title)
            put("totalAmount", expense.totalAmount)
            put("dateMillis", expense.dateMillis)
            put("paidByMember", expense.paidByMember)
            put("splitType", expense.splitType)
            put("sharesJson", expense.sharesJson)
        }
        db.update("expenses", values, "id = ?", arrayOf(expense.id.toString()))
        refreshExpenses(expense.groupId)
    }

    override suspend fun deleteExpense(expense: ExpenseEntity): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.delete("expenses", "id = ?", arrayOf(expense.id.toString()))
        refreshExpenses(expense.groupId)
    }

    override suspend fun deleteExpensesByGroupId(groupId: Long): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.delete("expenses", "groupId = ?", arrayOf(groupId.toString()))
        refreshExpenses(groupId)
    }
}

class SettlementDaoImpl(private val dbHelper: AppDatabase) : SettlementDao {
    private val settlementsFlowMap = mutableMapOf<Long, MutableStateFlow<List<SettlementEntity>>>()

    private fun getFlowForGroup(groupId: Long): MutableStateFlow<List<SettlementEntity>> {
        return settlementsFlowMap.getOrPut(groupId) {
            MutableStateFlow(querySettlementsForGroup(groupId))
        }
    }

    private fun refreshSettlements(groupId: Long) {
        val list = querySettlementsForGroup(groupId)
        getFlowForGroup(groupId).value = list
    }

    private fun querySettlementsForGroup(groupId: Long): List<SettlementEntity> {
        val db = dbHelper.readableDatabase
        val cursor: Cursor = db.query("settlements", null, "groupId = ?", arrayOf(groupId.toString()), null, null, "dateMillis DESC")
        val list = mutableListOf<SettlementEntity>()
        cursor.use { c ->
            val idIdx = c.getColumnIndexOrThrow("id")
            val groupIdIdx = c.getColumnIndexOrThrow("groupId")
            val payerIdx = c.getColumnIndexOrThrow("payerMember")
            val receiverIdx = c.getColumnIndexOrThrow("receiverMember")
            val amountIdx = c.getColumnIndexOrThrow("amount")
            val dateIdx = c.getColumnIndexOrThrow("dateMillis")
            val settledIdx = c.getColumnIndexOrThrow("isSettled")

            while (c.moveToNext()) {
                list.add(
                    SettlementEntity(
                        id = c.getLong(idIdx),
                        groupId = c.getLong(groupIdIdx),
                        payerMember = c.getString(payerIdx),
                        receiverMember = c.getString(receiverIdx),
                        amount = c.getDouble(amountIdx),
                        dateMillis = c.getLong(dateIdx),
                        isSettled = c.getInt(settledIdx) == 1
                    )
                )
            }
        }
        return list
    }

    override fun getSettlementsForGroup(groupId: Long): Flow<List<SettlementEntity>> {
        refreshSettlements(groupId)
        return getFlowForGroup(groupId).asStateFlow()
    }

    override suspend fun getSettlementsForGroupDirect(groupId: Long): List<SettlementEntity> = withContext(Dispatchers.IO) {
        querySettlementsForGroup(groupId)
    }

    override suspend fun insertSettlement(settlement: SettlementEntity): Long = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("groupId", settlement.groupId)
            put("payerMember", settlement.payerMember)
            put("receiverMember", settlement.receiverMember)
            put("amount", settlement.amount)
            put("dateMillis", settlement.dateMillis)
            put("isSettled", if (settlement.isSettled) 1 else 0)
        }
        val insertedId = db.insert("settlements", null, values)
        refreshSettlements(settlement.groupId)
        return@withContext insertedId
    }

    override suspend fun updateSettlement(settlement: SettlementEntity): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        val values = ContentValues().apply {
            put("payerMember", settlement.payerMember)
            put("receiverMember", settlement.receiverMember)
            put("amount", settlement.amount)
            put("dateMillis", settlement.dateMillis)
            put("isSettled", if (settlement.isSettled) 1 else 0)
        }
        db.update("settlements", values, "id = ?", arrayOf(settlement.id.toString()))
        refreshSettlements(settlement.groupId)
    }

    override suspend fun deleteSettlement(settlement: SettlementEntity): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.delete("settlements", "id = ?", arrayOf(settlement.id.toString()))
        refreshSettlements(settlement.groupId)
    }

    override suspend fun deleteSettlementsByGroupId(groupId: Long): Unit = withContext(Dispatchers.IO) {
        val db = dbHelper.writableDatabase
        db.delete("settlements", "groupId = ?", arrayOf(groupId.toString()))
        refreshSettlements(groupId)
    }
}

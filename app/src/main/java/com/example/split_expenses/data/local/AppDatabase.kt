package com.example.split_expenses.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    private val groupDaoImpl: GroupDao by lazy { GroupDaoImpl(this) }
    private val expenseDaoImpl: ExpenseDao by lazy { ExpenseDaoImpl(this) }
    private val settlementDaoImpl: SettlementDao by lazy { SettlementDaoImpl(this) }

    fun groupDao(): GroupDao = groupDaoImpl
    fun expenseDao(): ExpenseDao = expenseDaoImpl
    fun settlementDao(): SettlementDao = settlementDaoImpl

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE groups (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                name TEXT NOT NULL,
                description TEXT NOT NULL,
                membersJson TEXT NOT NULL,
                createdAt INTEGER NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                groupId INTEGER NOT NULL,
                title TEXT NOT NULL,
                totalAmount REAL NOT NULL,
                dateMillis INTEGER NOT NULL,
                paidByMember TEXT NOT NULL,
                splitType TEXT NOT NULL,
                sharesJson TEXT NOT NULL
            )
            """.trimIndent()
        )

        db.execSQL(
            """
            CREATE TABLE settlements (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                groupId INTEGER NOT NULL,
                payerMember TEXT NOT NULL,
                receiverMember TEXT NOT NULL,
                amount REAL NOT NULL,
                dateMillis INTEGER NOT NULL,
                isSettled INTEGER NOT NULL
            )
            """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS groups")
        db.execSQL("DROP TABLE IF EXISTS expenses")
        db.execSQL("DROP TABLE IF EXISTS settlements")
        onCreate(db)
    }

    companion object {
        private const val DATABASE_NAME = "split_expenses_sqlite.db"
        private const val DATABASE_VERSION = 1

        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = AppDatabase(context.applicationContext)
                INSTANCE = instance
                instance
            }
        }
    }
}

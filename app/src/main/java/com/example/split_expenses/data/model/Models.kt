package com.example.split_expenses.data.model

import org.json.JSONObject

enum class SplitType {
    EQUAL,      // Strictly equal split among checked members
    SHARES,     // Custom weighted shares (e.g., Alice: 1 share, Bob: 2 shares)
    EXACT,      // Exact amount per person / item amounts
    PERCENTAGE  // Percentage per person (sum = 100%)
}

enum class AppTheme(val label: String) {
    SYSTEM_DEFAULT("System Default"),
    LIGHT("Light Theme"),
    DARK("Dark Theme"),
    DYNAMIC("Material You / Dynamic")
}

data class Currency(
    val code: String,
    val symbol: String,
    val name: String
) {
    companion object {
        val DEFAULT = Currency("INR", "₹", "Indian Rupee")
        val ALL_CURRENCIES = listOf(
            Currency("INR", "₹", "Indian Rupee"),
            Currency("USD", "$", "US Dollar"),
            Currency("EUR", "€", "Euro"),
            Currency("GBP", "£", "British Pound"),
            Currency("JPY", "¥", "Japanese Yen"),
            Currency("AUD", "A$", "Australian Dollar"),
            Currency("CAD", "C$", "Canadian Dollar"),
            Currency("KRW", "₩", "South Korean Won"),
            Currency("SGD", "S$", "Singapore Dollar"),
            Currency("AED", "AED", "UAE Dirham")
        )
    }
}

data class GroupEntity(
    val id: Long = 0,
    val name: String,
    val description: String,
    val membersJson: String, // JSON Array of member names e.g. ["Alice", "Bob"]
    val createdAt: Long = System.currentTimeMillis()
) {
    fun getMembersList(): List<String> {
        if (membersJson.isBlank()) return emptyList()
        return try {
            val array = org.json.JSONArray(membersJson)
            (0 until array.length()).map { array.getString(it) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    companion object {
        fun createMembersJson(members: List<String>): String {
            val array = org.json.JSONArray()
            members.map { it.trim() }.filter { it.isNotEmpty() }.distinct().forEach { array.put(it) }
            return array.toString()
        }
    }
}

data class ExpenseEntity(
    val id: Long = 0,
    val groupId: Long,
    val title: String,
    val totalAmount: Double,
    val dateMillis: Long = System.currentTimeMillis(),
    val paidByMember: String,
    val splitType: String = SplitType.EQUAL.name,
    val sharesJson: String // JSON Object of member -> share/exact/percentage
) {
    fun getSharesMap(): Map<String, Double> {
        if (sharesJson.isBlank()) return emptyMap()
        return try {
            val json = JSONObject(sharesJson)
            val map = mutableMapOf<String, Double>()
            val keys = json.keys()
            while (keys.hasNext()) {
                val key = keys.next()
                map[key] = json.getDouble(key)
            }
            map
        } catch (e: Exception) {
            emptyMap()
        }
    }

    companion object {
        fun createSharesJson(shares: Map<String, Double>): String {
            val json = JSONObject()
            shares.forEach { (member, value) ->
                json.put(member, value)
            }
            return json.toString()
        }
    }
}

data class SettlementEntity(
    val id: Long = 0,
    val groupId: Long,
    val payerMember: String,
    val receiverMember: String,
    val amount: Double,
    val dateMillis: Long = System.currentTimeMillis(),
    val isSettled: Boolean = true
)

// Domain models
data class Group(
    val id: Long,
    val name: String,
    val description: String,
    val members: List<String>,
    val createdAt: Long
)

data class Expense(
    val id: Long,
    val groupId: Long,
    val title: String,
    val totalAmount: Double,
    val dateMillis: Long,
    val paidByMember: String,
    val splitType: SplitType,
    val shares: Map<String, Double>
)

data class Settlement(
    val id: Long,
    val groupId: Long,
    val payerMember: String,
    val receiverMember: String,
    val amount: Double,
    val dateMillis: Long,
    val isSettled: Boolean
)

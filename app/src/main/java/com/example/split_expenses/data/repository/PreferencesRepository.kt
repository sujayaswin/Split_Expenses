package com.example.split_expenses.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.split_expenses.data.model.AppTheme
import com.example.split_expenses.data.model.Currency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class PreferencesRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("split_expenses_prefs", Context.MODE_PRIVATE)

    private val _selectedCurrency = MutableStateFlow(getSavedCurrency())
    val selectedCurrency: StateFlow<Currency> = _selectedCurrency.asStateFlow()

    private val _activeGroupId = MutableStateFlow(getSavedActiveGroupId())
    val activeGroupId: StateFlow<Long> = _activeGroupId.asStateFlow()

    private val _selectedTheme = MutableStateFlow(getSavedTheme())
    val selectedTheme: StateFlow<AppTheme> = _selectedTheme.asStateFlow()

    private fun getSavedCurrency(): Currency {
        val code = prefs.getString(KEY_CURRENCY_CODE, "INR") ?: "INR"
        val symbol = prefs.getString(KEY_CURRENCY_SYMBOL, "₹") ?: "₹"
        val name = prefs.getString(KEY_CURRENCY_NAME, "Indian Rupee") ?: "Indian Rupee"
        return Currency(code, symbol, name)
    }

    fun setCurrency(currency: Currency) {
        prefs.edit()
            .putString(KEY_CURRENCY_CODE, currency.code)
            .putString(KEY_CURRENCY_SYMBOL, currency.symbol)
            .putString(KEY_CURRENCY_NAME, currency.name)
            .apply()
        _selectedCurrency.value = currency
    }

    private fun getSavedActiveGroupId(): Long {
        return prefs.getLong(KEY_ACTIVE_GROUP_ID, -1L)
    }

    fun setActiveGroupId(groupId: Long) {
        prefs.edit().putLong(KEY_ACTIVE_GROUP_ID, groupId).apply()
        _activeGroupId.value = groupId
    }

    private fun getSavedTheme(): AppTheme {
        val saved = prefs.getString(KEY_THEME_MODE, AppTheme.LIGHT.name) ?: AppTheme.LIGHT.name
        return try {
            AppTheme.valueOf(saved)
        } catch (e: Exception) {
            AppTheme.LIGHT
        }
    }

    fun setTheme(theme: AppTheme) {
        prefs.edit().putString(KEY_THEME_MODE, theme.name).apply()
        _selectedTheme.value = theme
    }

    companion object {
        private const val KEY_CURRENCY_CODE = "currency_code"
        private const val KEY_CURRENCY_SYMBOL = "currency_symbol"
        private const val KEY_CURRENCY_NAME = "currency_name"
        private const val KEY_ACTIVE_GROUP_ID = "active_group_id"
        private const val KEY_THEME_MODE = "theme_mode"
    }
}

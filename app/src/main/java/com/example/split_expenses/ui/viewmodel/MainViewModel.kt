package com.example.split_expenses.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.split_expenses.data.local.AppDatabase
import com.example.split_expenses.data.model.AppTheme
import com.example.split_expenses.data.model.Currency
import com.example.split_expenses.data.model.Expense
import com.example.split_expenses.data.model.Group
import com.example.split_expenses.data.model.Settlement
import com.example.split_expenses.data.model.SplitType
import com.example.split_expenses.data.repository.ExpenseRepository
import com.example.split_expenses.data.repository.PreferencesRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val expenseRepository = ExpenseRepository(db)
    private val preferencesRepository = PreferencesRepository(application)

    val selectedCurrency: StateFlow<Currency> = preferencesRepository.selectedCurrency
    val selectedTheme: StateFlow<AppTheme> = preferencesRepository.selectedTheme

    val allGroups: StateFlow<List<Group>> = expenseRepository.allGroups
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeGroupId: StateFlow<Long> = preferencesRepository.activeGroupId

    val activeGroup: StateFlow<Group?> = combine(allGroups, activeGroupId) { groups, activeId ->
        val group = groups.find { it.id == activeId } ?: groups.firstOrNull()
        if (group != null && group.id != activeId) {
            preferencesRepository.setActiveGroupId(group.id)
        }
        group
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val expenses: StateFlow<List<Expense>> = activeGroup.flatMapLatest { group ->
        if (group != null) expenseRepository.getExpensesForGroup(group.id)
        else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settlements: StateFlow<List<Settlement>> = activeGroup.flatMapLatest { group ->
        if (group != null) expenseRepository.getSettlementsForGroup(group.id)
        else flowOf(emptyList())
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dialog state
    private val _showAddGroupDialog = MutableStateFlow(false)
    val showAddGroupDialog: StateFlow<Boolean> = _showAddGroupDialog.asStateFlow()

    private val _editingGroup = MutableStateFlow<Group?>(null)
    val editingGroup: StateFlow<Group?> = _editingGroup.asStateFlow()

    private val _showAddExpenseDialog = MutableStateFlow(false)
    val showAddExpenseDialog: StateFlow<Boolean> = _showAddExpenseDialog.asStateFlow()

    private val _editingExpense = MutableStateFlow<Expense?>(null)
    val editingExpense: StateFlow<Expense?> = _editingExpense.asStateFlow()

    private val _showSettingsDialog = MutableStateFlow(false)
    val showSettingsDialog: StateFlow<Boolean> = _showSettingsDialog.asStateFlow()

    private val _showManageGroupsDialog = MutableStateFlow(false)
    val showManageGroupsDialog: StateFlow<Boolean> = _showManageGroupsDialog.asStateFlow()

    private val _showPrivacyPolicyDialog = MutableStateFlow(false)
    val showPrivacyPolicyDialog: StateFlow<Boolean> = _showPrivacyPolicyDialog.asStateFlow()

    private val _showSettlementDialog = MutableStateFlow(false)
    val showSettlementDialog: StateFlow<Boolean> = _showSettlementDialog.asStateFlow()

    private val _prefilledSettlementPayer = MutableStateFlow("")
    val prefilledSettlementPayer: StateFlow<String> = _prefilledSettlementPayer.asStateFlow()

    private val _prefilledSettlementReceiver = MutableStateFlow("")
    val prefilledSettlementReceiver: StateFlow<String> = _prefilledSettlementReceiver.asStateFlow()

    private val _prefilledSettlementAmount = MutableStateFlow(0.0)
    val prefilledSettlementAmount: StateFlow<Double> = _prefilledSettlementAmount.asStateFlow()

    private val _selectedTab = MutableStateFlow(0)
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    private val _selectedMemberForIndividual = MutableStateFlow<String?>(null)
    val selectedMemberForIndividual: StateFlow<String?> = _selectedMemberForIndividual.asStateFlow()

    fun selectTab(index: Int) {
        _selectedTab.value = index
    }

    fun selectMemberForIndividual(member: String?) {
        _selectedMemberForIndividual.value = member
    }

    fun selectGroup(groupId: Long) {
        preferencesRepository.setActiveGroupId(groupId)
    }

    fun setCurrency(currency: Currency) {
        preferencesRepository.setCurrency(currency)
    }

    fun setTheme(theme: AppTheme) {
        preferencesRepository.setTheme(theme)
    }

    fun openPrivacyPolicyDialog() {
        _showPrivacyPolicyDialog.value = true
    }

    fun closePrivacyPolicyDialog() {
        _showPrivacyPolicyDialog.value = false
    }

    // Dialog trigger methods
    fun openAddGroupDialog(groupToEdit: Group? = null) {
        _editingGroup.value = groupToEdit
        _showAddGroupDialog.value = true
    }

    fun closeAddGroupDialog() {
        _showAddGroupDialog.value = false
        _editingGroup.value = null
    }

    fun openAddExpenseDialog(expenseToEdit: Expense? = null) {
        _editingExpense.value = expenseToEdit
        _showAddExpenseDialog.value = true
    }

    fun closeAddExpenseDialog() {
        _showAddExpenseDialog.value = false
        _editingExpense.value = null
    }

    fun openSettingsDialog() {
        _showSettingsDialog.value = true
    }

    fun closeSettingsDialog() {
        _showSettingsDialog.value = false
    }

    fun openManageGroupsDialog() {
        _showManageGroupsDialog.value = true
    }

    fun closeManageGroupsDialog() {
        _showManageGroupsDialog.value = false
    }

    fun openSettlementDialog(payer: String = "", receiver: String = "", amount: Double = 0.0) {
        _prefilledSettlementPayer.value = payer
        _prefilledSettlementReceiver.value = receiver
        _prefilledSettlementAmount.value = amount
        _showSettlementDialog.value = true
    }

    fun closeSettlementDialog() {
        _showSettlementDialog.value = false
        _prefilledSettlementPayer.value = ""
        _prefilledSettlementReceiver.value = ""
        _prefilledSettlementAmount.value = 0.0
    }

    // Data modification methods
    fun saveGroup(name: String, description: String, members: List<String>) {
        viewModelScope.launch {
            val editing = _editingGroup.value
            if (editing != null) {
                expenseRepository.updateGroup(editing.id, name, description, members)
            } else {
                val newId = expenseRepository.insertGroup(name, description, members)
                preferencesRepository.setActiveGroupId(newId)
            }
            closeAddGroupDialog()
        }
    }

    fun deleteGroup(group: Group) {
        viewModelScope.launch {
            expenseRepository.deleteGroup(group.id)
        }
    }

    fun saveExpense(
        title: String,
        totalAmount: Double,
        dateMillis: Long,
        paidByMember: String,
        splitType: SplitType,
        shares: Map<String, Double>
    ) {
        val currentGroup = activeGroup.value ?: return
        viewModelScope.launch {
            val editing = _editingExpense.value
            if (editing != null) {
                expenseRepository.updateExpense(
                    id = editing.id,
                    groupId = currentGroup.id,
                    title = title,
                    totalAmount = totalAmount,
                    dateMillis = dateMillis,
                    paidByMember = paidByMember,
                    splitType = splitType,
                    shares = shares
                )
            } else {
                expenseRepository.insertExpense(
                    groupId = currentGroup.id,
                    title = title,
                    totalAmount = totalAmount,
                    dateMillis = dateMillis,
                    paidByMember = paidByMember,
                    splitType = splitType,
                    shares = shares
                )
            }
            closeAddExpenseDialog()
        }
    }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            expenseRepository.deleteExpense(expense)
        }
    }

    fun saveSettlement(payerMember: String, receiverMember: String, amount: Double) {
        val currentGroup = activeGroup.value ?: return
        viewModelScope.launch {
            expenseRepository.insertSettlement(
                groupId = currentGroup.id,
                payerMember = payerMember,
                receiverMember = receiverMember,
                amount = amount,
                dateMillis = System.currentTimeMillis(),
                isSettled = true
            )
            closeSettlementDialog()
        }
    }

    fun deleteSettlement(settlement: Settlement) {
        viewModelScope.launch {
            expenseRepository.deleteSettlement(settlement)
        }
    }
}

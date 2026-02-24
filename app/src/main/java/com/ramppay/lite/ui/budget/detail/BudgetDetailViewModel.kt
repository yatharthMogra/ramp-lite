package com.ramppay.lite.ui.budget.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ramppay.lite.domain.model.BudgetStatus
import com.ramppay.lite.domain.model.BudgetWithTransactions
import com.ramppay.lite.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class BudgetDetailUiState(
    val isLoading: Boolean = true,
    val data: BudgetWithTransactions? = null,
    val errorMessage: String? = null
)

sealed interface BudgetDetailUiEvent {
    data class ShowMessage(val message: String) : BudgetDetailUiEvent
}

class BudgetDetailViewModel(
    private val budgetId: String,
    private val budgetRepository: BudgetRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetDetailUiState())
    val uiState: StateFlow<BudgetDetailUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BudgetDetailUiEvent>()
    val events: SharedFlow<BudgetDetailUiEvent> = _events.asSharedFlow()

    init {
        observeBudget()
    }

    private fun observeBudget() {
        viewModelScope.launch {
            budgetRepository.getBudget(budgetId)
                .catch { throwable ->
                    _uiState.value = BudgetDetailUiState(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load budget"
                    )
                }
                .collect { budget ->
                    _uiState.value = BudgetDetailUiState(
                        isLoading = false,
                        data = budget
                    )
                }
        }
    }

    fun addTransaction(
        amount: Double,
        merchant: String,
        category: String,
        date: Long,
        note: String?
    ) {
        if (amount <= 0.0 || merchant.isBlank() || category.isBlank()) {
            viewModelScope.launch { _events.emit(BudgetDetailUiEvent.ShowMessage("Enter valid transaction details")) }
            return
        }
        viewModelScope.launch {
            val status = budgetRepository.addTransaction(
                budgetId = budgetId,
                amount = amount,
                merchant = merchant,
                category = category,
                createdAt = date,
                note = note
            )
            when (status) {
                BudgetStatus.WARNING -> _events.emit(BudgetDetailUiEvent.ShowMessage("Approaching limit"))
                BudgetStatus.OVER_LIMIT -> _events.emit(BudgetDetailUiEvent.ShowMessage("Over limit"))
                BudgetStatus.OK -> _events.emit(BudgetDetailUiEvent.ShowMessage("Transaction added"))
            }
        }
    }

    fun updateBudget(name: String, limit: Double) {
        if (name.isBlank() || limit <= 0.0) {
            viewModelScope.launch { _events.emit(BudgetDetailUiEvent.ShowMessage("Enter valid budget values")) }
            return
        }
        viewModelScope.launch {
            budgetRepository.updateBudget(budgetId, name, limit)
            _events.emit(BudgetDetailUiEvent.ShowMessage("Budget updated"))
        }
    }

    companion object {
        fun factory(budgetId: String, budgetRepository: BudgetRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BudgetDetailViewModel(budgetId, budgetRepository) as T
                }
            }
        }
    }
}

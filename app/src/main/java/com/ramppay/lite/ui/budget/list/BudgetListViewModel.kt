package com.ramppay.lite.ui.budget.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.ramppay.lite.domain.model.Budget
import com.ramppay.lite.domain.repository.BudgetRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

data class BudgetListUiState(
    val isLoading: Boolean = true,
    val budgets: List<Budget> = emptyList(),
    val errorMessage: String? = null
)

sealed interface BudgetListUiEvent {
    data class ShowMessage(val message: String) : BudgetListUiEvent
}

class BudgetListViewModel(
    private val budgetRepository: BudgetRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(BudgetListUiState())
    val uiState: StateFlow<BudgetListUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<BudgetListUiEvent>()
    val events: SharedFlow<BudgetListUiEvent> = _events.asSharedFlow()

    init {
        observeBudgets()
    }

    private fun observeBudgets() {
        viewModelScope.launch {
            budgetRepository.getBudgets()
                .catch { throwable ->
                    _uiState.value = BudgetListUiState(
                        isLoading = false,
                        errorMessage = throwable.message ?: "Unable to load budgets"
                    )
                }
                .collect { budgets ->
                    _uiState.value = BudgetListUiState(
                        isLoading = false,
                        budgets = budgets
                    )
                }
        }
    }

    fun createBudget(name: String, totalLimit: Double) {
        if (name.isBlank() || totalLimit <= 0.0) {
            viewModelScope.launch { _events.emit(BudgetListUiEvent.ShowMessage("Enter a valid name and limit")) }
            return
        }
        viewModelScope.launch {
            budgetRepository.createBudget(name, totalLimit)
        }
    }

    fun archiveBudget(id: String) {
        viewModelScope.launch {
            budgetRepository.archiveBudget(id)
            _events.emit(BudgetListUiEvent.ShowMessage("Budget archived"))
        }
    }

    companion object {
        fun factory(budgetRepository: BudgetRepository): ViewModelProvider.Factory {
            return object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BudgetListViewModel(budgetRepository) as T
                }
            }
        }
    }
}

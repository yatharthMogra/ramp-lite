package com.ramppay.lite.domain.usecase

import com.ramppay.lite.domain.model.BudgetStatus

class ComputeBudgetStatusUseCase {
    operator fun invoke(totalLimit: Double, remainingAmount: Double): BudgetStatus {
        if (remainingAmount < 0.0) return BudgetStatus.OVER_LIMIT
        if (totalLimit <= 0.0) return BudgetStatus.WARNING
        return if ((remainingAmount / totalLimit) < 0.2) BudgetStatus.WARNING else BudgetStatus.OK
    }
}

package com.wu.service;

import com.wu.dto.AccountBalanceResponse;
import com.wu.dto.BudgetUsageResponse;
import com.wu.dto.CategoryExpenseSummaryResponse;
import com.wu.dto.MonthlySummaryResponse;
import java.util.List;

public interface LedgerStatisticsService {

    MonthlySummaryResponse getMonthlySummary(Long userId, Integer year, Integer month);

    List<CategoryExpenseSummaryResponse> getCategoryExpenseSummary(Long userId, Integer year, Integer month);

    List<AccountBalanceResponse> getAccountBalances(Long userId);

    List<BudgetUsageResponse> getBudgetUsages(Long userId, String budgetMonth);
}

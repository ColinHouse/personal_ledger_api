package com.wu.service;

import com.wu.vo.AccountBalanceVo;
import com.wu.vo.BudgetUsageVo;
import com.wu.vo.CategoryExpenseSummaryVo;
import com.wu.vo.MonthlySummaryVo;
import java.util.List;

public interface LedgerStatisticsService {

    MonthlySummaryVo getMonthlySummary(Long userId, Integer year, Integer month);

    List<CategoryExpenseSummaryVo> getCategoryExpenseSummary(Long userId, Integer year, Integer month);

    List<AccountBalanceVo> getAccountBalances(Long userId);

    List<BudgetUsageVo> getBudgetUsages(Long userId, String budgetMonth);
}

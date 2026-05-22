package com.wu.service.impl;

import com.wu.dto.AccountBalanceResponse;
import com.wu.dto.BudgetUsageResponse;
import com.wu.dto.CategoryExpenseSummaryResponse;
import com.wu.dto.MonthlySummaryResponse;
import com.wu.dto.TransactionTypeSummaryDto;
import com.wu.mapper.LedgerStatisticsMapper;
import com.wu.service.LedgerStatisticsService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LedgerStatisticsServiceImpl implements LedgerStatisticsService {

    private static final String TYPE_INCOME = "INCOME";
    private static final String TYPE_EXPENSE = "EXPENSE";

    private final LedgerStatisticsMapper ledgerStatisticsMapper;

    @Override
    public MonthlySummaryResponse getMonthlySummary(Long userId, Integer year, Integer month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        List<TransactionTypeSummaryDto> summaries = ledgerStatisticsMapper.selectMonthlyTypeSummary(
                userId, startDate, endDate);

        for (TransactionTypeSummaryDto summary : summaries) {
            BigDecimal amount = summary.getTotalAmount() == null ? BigDecimal.ZERO : summary.getTotalAmount();
            if (TYPE_INCOME.equals(summary.getType())) {
                totalIncome = amount;
            } else if (TYPE_EXPENSE.equals(summary.getType())) {
                totalExpense = amount;
            }
        }

        MonthlySummaryResponse response = new MonthlySummaryResponse();
        response.setYear(year);
        response.setMonth(month);
        response.setTotalIncome(totalIncome);
        response.setTotalExpense(totalExpense);
        response.setBalance(totalIncome.subtract(totalExpense));
        return response;
    }

    @Override
    public List<CategoryExpenseSummaryResponse> getCategoryExpenseSummary(Long userId, Integer year, Integer month) {
        YearMonth yearMonth = YearMonth.of(year, month);
        return ledgerStatisticsMapper.selectCategoryExpenseSummary(
                userId, yearMonth.atDay(1), yearMonth.plusMonths(1).atDay(1));
    }

    @Override
    public List<AccountBalanceResponse> getAccountBalances(Long userId) {
        return ledgerStatisticsMapper.selectAccountBalances(userId);
    }

    @Override
    public List<BudgetUsageResponse> getBudgetUsages(Long userId, String budgetMonth) {
        return ledgerStatisticsMapper.selectBudgetUsages(userId, budgetMonth);
    }
}

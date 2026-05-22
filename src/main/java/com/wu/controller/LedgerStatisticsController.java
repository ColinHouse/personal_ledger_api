package com.wu.controller;

import com.wu.dto.AccountBalanceResponse;
import com.wu.dto.BudgetUsageResponse;
import com.wu.dto.CategoryExpenseSummaryResponse;
import com.wu.dto.MonthlySummaryResponse;
import com.wu.service.LedgerStatisticsService;
import com.wu.util.AjaxResult;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/statistics")
@RequiredArgsConstructor
public class LedgerStatisticsController {

    private final LedgerStatisticsService ledgerStatisticsService;

    @GetMapping("/monthly-summary")
    public AjaxResult<MonthlySummaryResponse> getMonthlySummary(
            @RequestParam Long userId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        validateUserId(userId);
        validateYearMonth(year, month);
        return AjaxResult.success(ledgerStatisticsService.getMonthlySummary(userId, year, month));
    }

    @GetMapping("/category-expenses")
    public AjaxResult<List<CategoryExpenseSummaryResponse>> getCategoryExpenseSummary(
            @RequestParam Long userId,
            @RequestParam Integer year,
            @RequestParam Integer month) {
        validateUserId(userId);
        validateYearMonth(year, month);
        return AjaxResult.success(ledgerStatisticsService.getCategoryExpenseSummary(userId, year, month));
    }

    @GetMapping("/account-balances")
    public AjaxResult<List<AccountBalanceResponse>> getAccountBalances(@RequestParam Long userId) {
        validateUserId(userId);
        return AjaxResult.success(ledgerStatisticsService.getAccountBalances(userId));
    }

    @GetMapping("/budget-usages")
    public AjaxResult<List<BudgetUsageResponse>> getBudgetUsages(
            @RequestParam Long userId,
            @RequestParam String budgetMonth) {
        validateUserId(userId);
        validateBudgetMonth(budgetMonth);
        return AjaxResult.success(ledgerStatisticsService.getBudgetUsages(userId, budgetMonth));
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId must be greater than 0");
        }
    }

    private void validateYearMonth(Integer year, Integer month) {
        if (year == null || month == null) {
            throw new IllegalArgumentException("year and month are required");
        }
        if (month < 1 || month > 12) {
            throw new IllegalArgumentException("month must be between 1 and 12");
        }
        try {
            YearMonth.of(year, month);
        } catch (RuntimeException e) {
            throw new IllegalArgumentException("year and month are invalid");
        }
    }

    private void validateBudgetMonth(String budgetMonth) {
        try {
            YearMonth.parse(budgetMonth);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("budgetMonth must use yyyy-MM format");
        }
    }
}

package com.wu.controller;

import com.wu.service.LedgerStatisticsService;
import com.wu.util.AjaxResult;
import com.wu.vo.AccountBalanceVo;
import com.wu.vo.BudgetUsageVo;
import com.wu.vo.CategoryExpenseSummaryVo;
import com.wu.vo.MonthlySummaryVo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/statistics")
@RequiredArgsConstructor
@Validated
public class LedgerStatisticsController {

    private final LedgerStatisticsService ledgerStatisticsService;

    @GetMapping("/monthly-summary")
    public AjaxResult<MonthlySummaryVo> getMonthlySummary(
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @RequestParam @NotNull(message = "年份不能为空") @Min(value = 1, message = "年份必须大于0") Integer year,
            @RequestParam @NotNull(message = "月份不能为空") @Min(value = 1, message = "月份必须在1到12之间") @Max(value = 12, message = "月份必须在1到12之间") Integer month) {
        validateUserId(userId);
        validateYearMonth(year, month);
        return AjaxResult.success(ledgerStatisticsService.getMonthlySummary(userId, year, month));
    }

    @GetMapping("/category-expenses")
    public AjaxResult<List<CategoryExpenseSummaryVo>> getCategoryExpenseSummary(
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @RequestParam @NotNull(message = "年份不能为空") @Min(value = 1, message = "年份必须大于0") Integer year,
            @RequestParam @NotNull(message = "月份不能为空") @Min(value = 1, message = "月份必须在1到12之间") @Max(value = 12, message = "月份必须在1到12之间") Integer month) {
        validateUserId(userId);
        validateYearMonth(year, month);
        return AjaxResult.success(ledgerStatisticsService.getCategoryExpenseSummary(userId, year, month));
    }

    @GetMapping("/account-balances")
    public AjaxResult<List<AccountBalanceVo>> getAccountBalances(
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        validateUserId(userId);
        return AjaxResult.success(ledgerStatisticsService.getAccountBalances(userId));
    }

    @GetMapping("/budget-usages")
    public AjaxResult<List<BudgetUsageVo>> getBudgetUsages(
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @RequestParam @NotBlank(message = "预算月份不能为空") @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "预算月份格式必须为 yyyy-MM") String budgetMonth) {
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

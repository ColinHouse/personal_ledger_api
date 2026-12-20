package com.wu.controller;

import com.wu.service.LedgerStatisticsService;
import com.wu.util.AjaxResult;
import com.wu.vo.AccountBalanceVo;
import com.wu.vo.BudgetUsageVo;
import com.wu.vo.CategoryExpenseSummaryVo;
import com.wu.vo.MonthlySummaryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ledger/statistics")
@Validated
@Tag(name = "統計レポート", description = "月次集計、カテゴリ別支出、口座残高、予算使用状況の統計。中文：月度汇总、分类支出、账户余额和预算使用情况统计")
public class LedgerStatisticsController {

    @Resource
    private LedgerStatisticsService ledgerStatisticsService;

    @Operation(summary = "月次収支サマリーを取得", description = "userId、年、月に基づいて収入、支出、残高を集計します。中文：根据 userId、年份和月份统计收入、支出和结余")
    @GetMapping("/monthly-summary")
    public AjaxResult<MonthlySummaryVo> getMonthlySummary(
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @Parameter(description = "年。中文：年份", required = true, example = "2026")
            @RequestParam @NotNull(message = "年份不能为空") @Min(value = 1, message = "年份必须大于0") @Max(value = 2100, message = "年份不能超过2100") Integer year,
            @Parameter(description = "月。1から12まで。中文：月份，1 到 12", required = true, example = "5")
            @RequestParam @NotNull(message = "月份不能为空") @Min(value = 1, message = "月份必须在1到12之间") @Max(value = 12, message = "月份必须在1到12之间") Integer month) {
        validateUserId(userId);
        validateYearMonth(year, month);
        return AjaxResult.success(ledgerStatisticsService.getMonthlySummary(userId, year, month));
    }

    @Operation(summary = "カテゴリ別支出サマリーを取得", description = "userId、年、月に基づいて EXPENSE カテゴリの支出金額を集計します。中文：根据 userId、年份和月份统计 EXPENSE 分类支出金额")
    @GetMapping("/category-expenses")
    public AjaxResult<List<CategoryExpenseSummaryVo>> getCategoryExpenseSummary(
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @Parameter(description = "年。中文：年份", required = true, example = "2026")
            @RequestParam @NotNull(message = "年份不能为空") @Min(value = 1, message = "年份必须大于0") @Max(value = 2100, message = "年份不能超过2100") Integer year,
            @Parameter(description = "月。1から12まで。中文：月份，1 到 12", required = true, example = "5")
            @RequestParam @NotNull(message = "月份不能为空") @Min(value = 1, message = "月份必须在1到12之间") @Max(value = 12, message = "月份必须在1到12之间") Integer month) {
        validateUserId(userId);
        validateYearMonth(year, month);
        return AjaxResult.success(ledgerStatisticsService.getCategoryExpenseSummary(userId, year, month));
    }

    @Operation(summary = "口座残高を計算", description = "口座の初期残高、収入記録、支出記録に基づいて現在残高を計算します。中文：根据账户初始余额、收入流水和支出流水计算当前余额")
    @GetMapping("/account-balances")
    public AjaxResult<List<AccountBalanceVo>> getAccountBalances(
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId) {
        validateUserId(userId);
        return AjaxResult.success(ledgerStatisticsService.getAccountBalances(userId));
    }

    @Operation(summary = "予算使用状況を取得", description = "userId と予算月に基づいて、予算額、使用済み金額、残り金額を集計します。中文：根据 userId 和预算月份统计预算金额、已用金额和剩余金额")
    @GetMapping("/budget-usages")
    public AjaxResult<List<BudgetUsageVo>> getBudgetUsages(
            @Parameter(description = "ユーザーID。中文：用户ID", required = true, example = "1")
            @RequestParam @NotNull(message = "userId不能为空") @Positive(message = "userId必须大于0") Long userId,
            @Parameter(description = "予算月。形式：yyyy-MM。中文：预算月份，格式 yyyy-MM", required = true, example = "2026-05")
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

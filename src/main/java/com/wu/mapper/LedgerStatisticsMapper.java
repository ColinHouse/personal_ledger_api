package com.wu.mapper;

import com.wu.dto.AccountBalanceResponse;
import com.wu.dto.BudgetUsageResponse;
import com.wu.dto.CategoryExpenseSummaryResponse;
import com.wu.dto.TransactionTypeSummaryDto;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface LedgerStatisticsMapper {

    List<TransactionTypeSummaryDto> selectMonthlyTypeSummary(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<CategoryExpenseSummaryResponse> selectCategoryExpenseSummary(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<AccountBalanceResponse> selectAccountBalances(@Param("userId") Long userId);

    List<BudgetUsageResponse> selectBudgetUsages(
            @Param("userId") Long userId,
            @Param("budgetMonth") String budgetMonth);
}

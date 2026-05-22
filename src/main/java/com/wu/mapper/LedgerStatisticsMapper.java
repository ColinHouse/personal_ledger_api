package com.wu.mapper;

import com.wu.dto.MonthlyTypeSummaryDto;
import com.wu.vo.AccountBalanceVo;
import com.wu.vo.BudgetUsageVo;
import com.wu.vo.CategoryExpenseSummaryVo;
import java.time.LocalDate;
import java.util.List;
import org.apache.ibatis.annotations.Param;

public interface LedgerStatisticsMapper {

    List<MonthlyTypeSummaryDto> selectMonthlyTypeSummary(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<CategoryExpenseSummaryVo> selectCategoryExpenseSummary(
            @Param("userId") Long userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);

    List<AccountBalanceVo> selectAccountBalances(@Param("userId") Long userId);

    List<BudgetUsageVo> selectBudgetUsages(
            @Param("userId") Long userId,
            @Param("budgetMonth") String budgetMonth,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}

package com.wu.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wu.domain.Users;
import com.wu.dto.MonthlyTypeSummaryDto;
import com.wu.exception.BusinessException;
import com.wu.mapper.LedgerStatisticsMapper;
import com.wu.mapper.UsersMapper;
import com.wu.service.LedgerStatisticsService;
import com.wu.util.ErrorEnum;
import com.wu.vo.AccountBalanceVo;
import com.wu.vo.BudgetUsageVo;
import com.wu.vo.CategoryExpenseSummaryVo;
import com.wu.vo.MonthlySummaryVo;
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
    private final UsersMapper usersMapper;

    @Override
    public MonthlySummaryVo getMonthlySummary(Long userId, Integer year, Integer month) {
        validateUserExists(userId);
        YearMonth yearMonth = YearMonth.of(year, month);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);

        BigDecimal totalIncome = BigDecimal.ZERO;
        BigDecimal totalExpense = BigDecimal.ZERO;
        List<MonthlyTypeSummaryDto> summaries = ledgerStatisticsMapper.selectMonthlyTypeSummary(
                userId, startDate, endDate);

        for (MonthlyTypeSummaryDto summary : summaries) {
            BigDecimal amount = summary.getTotalAmount() == null ? BigDecimal.ZERO : summary.getTotalAmount();
            if (TYPE_INCOME.equals(summary.getType())) {
                totalIncome = amount;
            } else if (TYPE_EXPENSE.equals(summary.getType())) {
                totalExpense = amount;
            }
        }

        MonthlySummaryVo response = new MonthlySummaryVo();
        response.setYear(year);
        response.setMonth(month);
        response.setTotalIncome(totalIncome);
        response.setTotalExpense(totalExpense);
        response.setBalance(totalIncome.subtract(totalExpense));
        return response;
    }

    @Override
    public List<CategoryExpenseSummaryVo> getCategoryExpenseSummary(Long userId, Integer year, Integer month) {
        validateUserExists(userId);
        YearMonth yearMonth = YearMonth.of(year, month);
        return ledgerStatisticsMapper.selectCategoryExpenseSummary(
                userId, yearMonth.atDay(1), yearMonth.plusMonths(1).atDay(1));
    }

    @Override
    public List<AccountBalanceVo> getAccountBalances(Long userId) {
        validateUserExists(userId);
        return ledgerStatisticsMapper.selectAccountBalances(userId);
    }

    @Override
    public List<BudgetUsageVo> getBudgetUsages(Long userId, String budgetMonth) {
        validateUserExists(userId);
        YearMonth yearMonth = YearMonth.parse(budgetMonth);
        LocalDate startDate = yearMonth.atDay(1);
        LocalDate endDate = yearMonth.plusMonths(1).atDay(1);
        return ledgerStatisticsMapper.selectBudgetUsages(userId, budgetMonth, startDate, endDate);
    }

    private void validateUserExists(Long userId) {
        validateUserId(userId);
        Long count = usersMapper.selectCount(new LambdaQueryWrapper<Users>()
                .eq(Users::getId, userId)
                .eq(Users::getIsDelete, 0));
        if (count == null || count == 0) {
            throw new BusinessException(ErrorEnum.NOT_FOUND, "用户不存在");
        }
    }

    private void validateUserId(Long userId) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("userId must be greater than 0");
        }
    }
}

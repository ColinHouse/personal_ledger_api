package com.wu.service;

import com.wu.domain.MonthlyBudgets;
import com.baomidou.mybatisplus.extension.service.IService;
import com.wu.dto.budgets.MonthlyBudgetsCreateRequestDto;
import com.wu.dto.budgets.MonthlyBudgetsUpdateRequestDto;
import com.wu.vo.MonthlyBudgetsVo;
import java.util.List;

/**
* @author wu
* @description 针对表【monthly_budgets(月度预算表)】的数据库操作Service
* @createDate 2026-05-22 23:46:46
*/
public interface MonthlyBudgetsService extends IService<MonthlyBudgets> {

    List<MonthlyBudgetsVo> listBudgets(Long userId, String budgetMonth);

    MonthlyBudgetsVo getBudget(Long id, Long userId);

    MonthlyBudgetsVo createBudget(Long userId, MonthlyBudgetsCreateRequestDto request);

    MonthlyBudgetsVo updateBudget(Long id, Long userId, MonthlyBudgetsUpdateRequestDto request);

    void deleteBudget(Long id, Long userId);
}

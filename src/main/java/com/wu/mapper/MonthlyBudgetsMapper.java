package com.wu.mapper;

import com.wu.domain.MonthlyBudgets;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wu.vo.MonthlyBudgetsVo;
import java.util.List;
import org.apache.ibatis.annotations.Param;

/**
* @author wu
* @description 针对表【monthly_budgets(月度预算表)】的数据库操作Mapper
* @createDate 2026-05-22 23:46:46
* @Entity com.wu.domain.MonthlyBudgets
*/
public interface MonthlyBudgetsMapper extends BaseMapper<MonthlyBudgets> {

    List<MonthlyBudgetsVo> selectBudgetList(
            @Param("userId") Long userId,
            @Param("budgetMonth") String budgetMonth);

    MonthlyBudgetsVo selectBudgetDetail(
            @Param("id") Long id,
            @Param("userId") Long userId);

    Long countActiveByUserIdAndCategoryId(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId);
}





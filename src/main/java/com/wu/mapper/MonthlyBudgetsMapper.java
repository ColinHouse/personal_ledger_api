package com.wu.mapper;

import com.wu.domain.MonthlyBudgets;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;

/**
* @author wu
* @description 针对表【monthly_budgets(月度预算表)】的数据库操作Mapper
* @createDate 2026-05-22 23:46:46
* @Entity com.wu.domain.MonthlyBudgets
*/
public interface MonthlyBudgetsMapper extends BaseMapper<MonthlyBudgets> {

    Long countActiveByUserIdAndCategoryId(
            @Param("userId") Long userId,
            @Param("categoryId") Long categoryId);
}





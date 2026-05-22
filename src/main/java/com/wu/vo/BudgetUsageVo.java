package com.wu.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class BudgetUsageVo {

    private String budgetMonth;

    private Long categoryId;

    private String categoryName;

    private BigDecimal budgetAmount;

    private BigDecimal usedAmount;

    private BigDecimal remainingAmount;
}

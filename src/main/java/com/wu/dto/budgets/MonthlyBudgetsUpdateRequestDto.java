package com.wu.dto.budgets;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlyBudgetsUpdateRequestDto {

    @NotNull(message = "userId不能为空")
    private Long userId;

    private Long categoryId;

    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "预算月份格式必须为 yyyy-MM")
    private String budgetMonth;

    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;
}

package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "预算使用情况响应")
public class BudgetUsageVo {

    @Schema(description = "预算月份", example = "2026-05")
    private String budgetMonth;

    @Schema(description = "分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "分类名称", example = "午餐")
    private String categoryName;

    @Schema(description = "预算金额", example = "50000.00")
    private BigDecimal budgetAmount;

    @Schema(description = "已使用金额", example = "11050.00")
    private BigDecimal usedAmount;

    @Schema(description = "剩余金额", example = "38950.00")
    private BigDecimal remainingAmount;
}

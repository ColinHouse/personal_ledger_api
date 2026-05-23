package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "予算使用状況レスポンス。中文：预算使用情况响应")
public class BudgetUsageVo {

    @Schema(description = "予算月。中文：预算月份", example = "2026-05")
    private String budgetMonth;

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "カテゴリ名。中文：分类名称", example = "昼食")
    private String categoryName;

    @Schema(description = "予算金額。中文：预算金额", example = "50000.00")
    private BigDecimal budgetAmount;

    @Schema(description = "使用済み金額。中文：已使用金额", example = "11050.00")
    private BigDecimal usedAmount;

    @Schema(description = "残り金額。中文：剩余金额", example = "38950.00")
    private BigDecimal remainingAmount;
}

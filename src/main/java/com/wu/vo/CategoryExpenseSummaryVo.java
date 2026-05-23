package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "カテゴリ別支出サマリーレスポンス。中文：分类支出汇总响应")
public class CategoryExpenseSummaryVo {

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "カテゴリ名。中文：分类名称", example = "昼食")
    private String categoryName;

    @Schema(description = "支出合計金額。中文：支出总金额", example = "11050.00")
    private BigDecimal totalAmount;
}

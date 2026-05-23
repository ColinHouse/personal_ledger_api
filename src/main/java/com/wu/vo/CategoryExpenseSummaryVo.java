package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "分类支出汇总响应")
public class CategoryExpenseSummaryVo {

    @Schema(description = "分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "分类名称", example = "午餐")
    private String categoryName;

    @Schema(description = "支出总金额", example = "11050.00")
    private BigDecimal totalAmount;
}

package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "月次予算レスポンス。中文：月度预算响应")
public class MonthlyBudgetsVo {

    @Schema(description = "予算ID。中文：预算ID", example = "1")
    private Long id;

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    private Long userId;

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "カテゴリ名。中文：分类名称", example = "昼食")
    private String categoryName;

    @Schema(description = "予算月。中文：预算月份", example = "2026-05")
    private String budgetMonth;

    @Schema(description = "予算金額。中文：预算金额", example = "50000.00")
    private BigDecimal amount;

    @Schema(description = "作成日時。中文：创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新日時。中文：更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

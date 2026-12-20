package com.wu.dto.budgets;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "月次予算登録リクエスト。中文：新增月度预算请求")
public class MonthlyBudgetsCreateRequestDto {

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "支出カテゴリID。中文：支出分类ID", example = "3")
    @NotNull(message = "categoryId不能为空")
    private Long categoryId;

    @Schema(description = "予算月。形式：yyyy-MM。中文：预算月份，格式 yyyy-MM", example = "2026-05")
    @NotBlank(message = "预算月份不能为空")
    @Pattern(regexp = "^\\d{4}-\\d{2}$", message = "预算月份格式必须为 yyyy-MM")
    private String budgetMonth;

    @Schema(description = "予算金額。0より大きい必要があります。中文：预算金额，必须大于0", example = "50000.00")
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    @Digits(integer = 16, fraction = 2, message = "金额最多16位整数、2位小数")
    private BigDecimal amount;
}

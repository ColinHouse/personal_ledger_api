package com.wu.dto.transactions;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
@Schema(description = "収支記録登録リクエスト。中文：新增流水请求")
public class LedgerTransactionsCreateRequestDto {

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "口座ID。中文：账户ID", example = "1")
    @NotNull(message = "accountId不能为空")
    private Long accountId;

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    @NotNull(message = "categoryId不能为空")
    private Long categoryId;

    @Schema(description = "記録種別：INCOME または EXPENSE。中文：流水类型", example = "EXPENSE")
    @NotBlank(message = "流水类型不能为空")
    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Schema(description = "金額。0より大きい必要があります。中文：金额，必须大于0", example = "850.00")
    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    @Digits(integer = 16, fraction = 2, message = "金额最多16位整数、2位小数")
    private BigDecimal amount;

    @Schema(description = "取引日。中文：交易日期", example = "2026-05-02")
    @NotNull(message = "交易日期不能为空")
    private LocalDate transactionDate;

    @Schema(description = "メモ。中文：备注", example = "昼食")
    @Size(max = 255, message = "备注长度不能超过255")
    private String description;
}

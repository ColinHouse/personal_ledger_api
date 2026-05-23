package com.wu.dto.transactions;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
@Schema(description = "修改流水请求")
public class LedgerTransactionsUpdateRequestDto {

    @Schema(description = "用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "账户ID", example = "1")
    private Long accountId;

    @Schema(description = "分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "流水类型：INCOME 或 EXPENSE", example = "EXPENSE")
    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Schema(description = "金额，必须大于 0", example = "900.00")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;

    @Schema(description = "交易日期", example = "2026-05-02")
    private LocalDate transactionDate;

    @Schema(description = "备注", example = "午饭更新")
    @Size(max = 255, message = "备注长度不能超过255")
    private String description;
}

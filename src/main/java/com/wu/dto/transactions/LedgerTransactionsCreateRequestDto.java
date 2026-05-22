package com.wu.dto.transactions;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class LedgerTransactionsCreateRequestDto {

    @NotNull(message = "userId不能为空")
    private Long userId;

    @NotNull(message = "accountId不能为空")
    private Long accountId;

    @NotNull(message = "categoryId不能为空")
    private Long categoryId;

    @NotBlank(message = "流水类型不能为空")
    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    @NotNull(message = "金额不能为空")
    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;

    @NotNull(message = "交易日期不能为空")
    private LocalDate transactionDate;

    @Size(max = 255, message = "备注长度不能超过255")
    private String description;
}

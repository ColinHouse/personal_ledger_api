package com.wu.dto.transactions;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class LedgerTransactionsUpdateRequestDto {

    @NotNull(message = "userId不能为空")
    private Long userId;

    private Long accountId;

    private Long categoryId;

    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    @DecimalMin(value = "0.01", message = "金额必须大于0")
    private BigDecimal amount;

    private LocalDate transactionDate;

    @Size(max = 255, message = "备注长度不能超过255")
    private String description;
}

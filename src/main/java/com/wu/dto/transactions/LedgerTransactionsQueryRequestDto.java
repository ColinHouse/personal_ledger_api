package com.wu.dto.transactions;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class LedgerTransactionsQueryRequestDto {

    @NotNull(message = "userId不能为空")
    private Long userId;

    @Min(value = 1, message = "pageNum必须大于0")
    private Integer pageNum = 1;

    @Min(value = 1, message = "pageSize必须大于0")
    private Integer pageSize = 10;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    private Long accountId;

    private Long categoryId;

    @Size(max = 255, message = "关键词长度不能超过255")
    private String keyword;
}

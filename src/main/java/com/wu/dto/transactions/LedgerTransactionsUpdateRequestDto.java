package com.wu.dto.transactions;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
public class LedgerTransactionsUpdateRequestDto {

    private Long userId;

    private Long accountId;

    private Long categoryId;

    private String type;

    private BigDecimal amount;

    private LocalDate transactionDate;

    private String description;
}

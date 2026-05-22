package com.wu.vo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class LedgerTransactionsVo {

    private Long id;

    private Long userId;

    private Long accountId;

    private String accountName;

    private Long categoryId;

    private String categoryName;

    private String type;

    private BigDecimal amount;

    private LocalDate transactionDate;

    private String description;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

package com.wu.dto.transactions;

import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
public class LedgerTransactionsQueryRequestDto {

    private Long userId;

    private Integer pageNum = 1;

    private Integer pageSize = 10;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    private String type;

    private Long accountId;

    private Long categoryId;

    private String keyword;
}

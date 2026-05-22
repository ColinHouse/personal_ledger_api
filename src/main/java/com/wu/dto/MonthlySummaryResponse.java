package com.wu.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlySummaryResponse {

    private Integer year;

    private Integer month;

    private BigDecimal totalIncome;

    private BigDecimal totalExpense;

    private BigDecimal balance;
}

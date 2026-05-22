package com.wu.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlySummaryVo {

    private Integer year;

    private Integer month;

    private BigDecimal totalIncome;

    private BigDecimal totalExpense;

    private BigDecimal balance;
}

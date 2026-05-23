package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "月度收入支出汇总响应")
public class MonthlySummaryVo {

    @Schema(description = "年份", example = "2026")
    private Integer year;

    @Schema(description = "月份", example = "5")
    private Integer month;

    @Schema(description = "收入总金额", example = "200000.00")
    private BigDecimal totalIncome;

    @Schema(description = "支出总金额", example = "11050.00")
    private BigDecimal totalExpense;

    @Schema(description = "结余，收入减支出", example = "188950.00")
    private BigDecimal balance;
}

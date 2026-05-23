package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "月次収支サマリーレスポンス。中文：月度收入支出汇总响应")
public class MonthlySummaryVo {

    @Schema(description = "年。中文：年份", example = "2026")
    private Integer year;

    @Schema(description = "月。中文：月份", example = "5")
    private Integer month;

    @Schema(description = "収入合計金額。中文：收入总金额", example = "200000.00")
    private BigDecimal totalIncome;

    @Schema(description = "支出合計金額。中文：支出总金额", example = "11050.00")
    private BigDecimal totalExpense;

    @Schema(description = "残高。収入から支出を引いた金額です。中文：结余，收入减支出", example = "188950.00")
    private BigDecimal balance;
}

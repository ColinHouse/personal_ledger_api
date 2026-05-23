package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "収支記録レスポンス。中文：流水响应")
public class LedgerTransactionsVo {

    @Schema(description = "収支記録ID。中文：流水ID", example = "1")
    private Long id;

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    private Long userId;

    @Schema(description = "口座ID。中文：账户ID", example = "1")
    private Long accountId;

    @Schema(description = "口座名。中文：账户名称", example = "現金")
    private String accountName;

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "カテゴリ名。中文：分类名称", example = "昼食")
    private String categoryName;

    @Schema(description = "記録種別：INCOME または EXPENSE。中文：流水类型", example = "EXPENSE")
    private String type;

    @Schema(description = "金額。中文：金额", example = "850.00")
    private BigDecimal amount;

    @Schema(description = "取引日。中文：交易日期", example = "2026-05-02")
    private LocalDate transactionDate;

    @Schema(description = "メモ。中文：备注", example = "昼食")
    private String description;

    @Schema(description = "作成日時。中文：创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新日時。中文：更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

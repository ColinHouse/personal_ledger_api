package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "流水响应")
public class LedgerTransactionsVo {

    @Schema(description = "流水ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "账户ID", example = "1")
    private Long accountId;

    @Schema(description = "账户名称", example = "现金")
    private String accountName;

    @Schema(description = "分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "分类名称", example = "午餐")
    private String categoryName;

    @Schema(description = "流水类型：INCOME 或 EXPENSE", example = "EXPENSE")
    private String type;

    @Schema(description = "金额", example = "850.00")
    private BigDecimal amount;

    @Schema(description = "交易日期", example = "2026-05-02")
    private LocalDate transactionDate;

    @Schema(description = "备注", example = "午饭")
    private String description;

    @Schema(description = "创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

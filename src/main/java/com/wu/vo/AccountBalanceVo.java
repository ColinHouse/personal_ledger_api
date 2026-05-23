package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "口座残高統計レスポンス。中文：账户余额统计响应")
public class AccountBalanceVo {

    @Schema(description = "口座ID。中文：账户ID", example = "1")
    private Long accountId;

    @Schema(description = "口座名。中文：账户名称", example = "現金")
    private String accountName;

    @Schema(description = "口座種別。中文：账户类型", example = "CASH")
    private String accountType;

    @Schema(description = "初期残高。中文：初始余额", example = "10000.00")
    private BigDecimal initialBalance;

    @Schema(description = "現在残高。中文：当前余额", example = "188950.00")
    private BigDecimal currentBalance;
}

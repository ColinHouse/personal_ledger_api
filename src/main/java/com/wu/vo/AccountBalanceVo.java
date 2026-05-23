package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "账户余额统计响应")
public class AccountBalanceVo {

    @Schema(description = "账户ID", example = "1")
    private Long accountId;

    @Schema(description = "账户名称", example = "现金")
    private String accountName;

    @Schema(description = "账户类型", example = "CASH")
    private String accountType;

    @Schema(description = "初始余额", example = "10000.00")
    private BigDecimal initialBalance;

    @Schema(description = "当前余额", example = "188950.00")
    private BigDecimal currentBalance;
}

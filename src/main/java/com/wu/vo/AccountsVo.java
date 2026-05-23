package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "账户响应")
public class AccountsVo {

    @Schema(description = "账户ID", example = "1")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "账户名称", example = "现金")
    private String name;

    @Schema(description = "账户类型：CASH, BANK, CREDIT_CARD, E_WALLET", example = "CASH")
    private String type;

    @Schema(description = "初始余额", example = "10000.00")
    private BigDecimal initialBalance;

    @Schema(description = "币种", example = "JPY")
    private String currency;

    @Schema(description = "备注", example = "日常现金账户")
    private String remark;

    @Schema(description = "创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

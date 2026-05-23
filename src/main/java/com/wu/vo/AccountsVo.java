package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "口座レスポンス。中文：账户响应")
public class AccountsVo {

    @Schema(description = "口座ID。中文：账户ID", example = "1")
    private Long id;

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    private Long userId;

    @Schema(description = "口座名。中文：账户名称", example = "現金")
    private String name;

    @Schema(description = "口座種別：CASH, BANK, CREDIT_CARD, E_WALLET。中文：账户类型", example = "CASH")
    private String type;

    @Schema(description = "初期残高。中文：初始余额", example = "10000.00")
    private BigDecimal initialBalance;

    @Schema(description = "通貨。中文：币种", example = "JPY")
    private String currency;

    @Schema(description = "メモ。中文：备注", example = "日常用の現金口座")
    private String remark;

    @Schema(description = "作成日時。中文：创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新日時。中文：更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

package com.wu.dto.accounts;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "口座更新リクエスト。中文：修改账户请求")
public class AccountsUpdateRequestDto {

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "口座名。中文：账户名称", example = "現金")
    @Size(max = 128, message = "账户名称长度不能超过128")
    private String name;

    @Schema(description = "口座種別：CASH, BANK, CREDIT_CARD, E_WALLET。中文：账户类型", example = "CASH")
    @Pattern(regexp = "CASH|BANK|CREDIT_CARD|E_WALLET", message = "账户类型只能是 CASH、BANK、CREDIT_CARD、E_WALLET")
    private String type;

    @Schema(description = "初期残高。中文：初始余额", example = "12000.00")
    @DecimalMin(value = "0.00", message = "初始余额不能小于0")
    @Digits(integer = 16, fraction = 2, message = "金额最多16位整数、2位小数")
    private BigDecimal initialBalance;

    @Schema(description = "通貨。中文：币种", example = "JPY")
    @Size(max = 16, message = "币种长度不能超过16")
    private String currency;

    @Schema(description = "メモ。中文：备注", example = "日常用の現金口座")
    @Size(max = 255, message = "备注长度不能超过255")
    private String remark;
}

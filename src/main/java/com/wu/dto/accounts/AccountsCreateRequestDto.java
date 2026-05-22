package com.wu.dto.accounts;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
public class AccountsCreateRequestDto {

    @NotNull(message = "userId不能为空")
    private Long userId;

    @NotBlank(message = "账户名称不能为空")
    @Size(max = 128, message = "账户名称长度不能超过128")
    private String name;

    @NotBlank(message = "账户类型不能为空")
    @Pattern(regexp = "CASH|BANK|CREDIT_CARD|E_WALLET", message = "账户类型只能是 CASH、BANK、CREDIT_CARD、E_WALLET")
    private String type;

    @DecimalMin(value = "0.00", message = "初始余额不能小于0")
    private BigDecimal initialBalance;

    @Size(max = 16, message = "币种长度不能超过16")
    private String currency;

    @Size(max = 255, message = "备注长度不能超过255")
    private String remark;
}

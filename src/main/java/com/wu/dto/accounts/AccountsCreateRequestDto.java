package com.wu.dto.accounts;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import lombok.Data;

@Data
@Schema(description = "新增账户请求")
public class AccountsCreateRequestDto {

    @Schema(description = "用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "账户名称", example = "现金")
    @NotBlank(message = "账户名称不能为空")
    @Size(max = 128, message = "账户名称长度不能超过128")
    private String name;

    @Schema(description = "账户类型：CASH, BANK, CREDIT_CARD, E_WALLET", example = "CASH")
    @NotBlank(message = "账户类型不能为空")
    @Pattern(regexp = "CASH|BANK|CREDIT_CARD|E_WALLET", message = "账户类型只能是 CASH、BANK、CREDIT_CARD、E_WALLET")
    private String type;

    @Schema(description = "初始余额；为空时默认为 0", example = "10000.00")
    @DecimalMin(value = "0.00", message = "初始余额不能小于0")
    private BigDecimal initialBalance;

    @Schema(description = "币种；为空时默认为 JPY", example = "JPY")
    @Size(max = 16, message = "币种长度不能超过16")
    private String currency;

    @Schema(description = "备注", example = "日常现金账户")
    @Size(max = 255, message = "备注长度不能超过255")
    private String remark;
}

package com.wu.dto.accounts;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AccountsUpdateRequestDto {

    private Long userId;

    private String name;

    private String type;

    private BigDecimal initialBalance;

    private String currency;

    private String remark;
}

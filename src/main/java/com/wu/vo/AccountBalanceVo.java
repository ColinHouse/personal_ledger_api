package com.wu.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AccountBalanceVo {

    private Long accountId;

    private String accountName;

    private String accountType;

    private BigDecimal initialBalance;

    private BigDecimal currentBalance;
}

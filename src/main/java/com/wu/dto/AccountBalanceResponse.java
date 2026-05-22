package com.wu.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class AccountBalanceResponse {

    private Long accountId;

    private String accountName;

    private String accountType;

    private BigDecimal initialBalance;

    private BigDecimal currentBalance;
}

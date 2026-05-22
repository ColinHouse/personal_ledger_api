package com.wu.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class AccountsVo {

    private Long id;

    private Long userId;

    private String name;

    private String type;

    private BigDecimal initialBalance;

    private String currency;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

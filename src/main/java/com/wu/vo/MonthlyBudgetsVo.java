package com.wu.vo;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

@Data
public class MonthlyBudgetsVo {

    private Long id;

    private Long userId;

    private Long categoryId;

    private String categoryName;

    private String budgetMonth;

    private BigDecimal amount;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

package com.wu.vo;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class CategoryExpenseSummaryVo {

    private Long categoryId;

    private String categoryName;

    private BigDecimal totalAmount;
}

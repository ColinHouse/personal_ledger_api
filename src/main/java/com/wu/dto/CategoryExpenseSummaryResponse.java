package com.wu.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class CategoryExpenseSummaryResponse {

    private Long categoryId;

    private String categoryName;

    private BigDecimal totalAmount;
}

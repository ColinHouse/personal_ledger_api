package com.wu.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class MonthlyTypeSummaryDto {

    private String type;

    private BigDecimal totalAmount;
}

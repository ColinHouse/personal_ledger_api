package com.wu.dto;

import java.math.BigDecimal;
import lombok.Data;

@Data
public class TransactionTypeSummaryDto {

    private String type;

    private BigDecimal totalAmount;
}

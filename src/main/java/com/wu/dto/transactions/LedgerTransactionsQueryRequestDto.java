package com.wu.dto.transactions;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

@Data
@Schema(description = "流水分页查询请求")
public class LedgerTransactionsQueryRequestDto {

    @Schema(description = "用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "页码，从 1 开始", example = "1")
    @Min(value = 1, message = "pageNum必须大于0")
    private Integer pageNum = 1;

    @Schema(description = "每页条数", example = "10")
    @Min(value = 1, message = "pageSize必须大于0")
    private Integer pageSize = 10;

    @Schema(description = "开始日期", example = "2026-05-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @Schema(description = "结束日期", example = "2026-05-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Schema(description = "流水类型：INCOME 或 EXPENSE", example = "EXPENSE")
    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Schema(description = "账户ID", example = "1")
    private Long accountId;

    @Schema(description = "分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "备注关键词，用于模糊搜索 description", example = "午饭")
    @Size(max = 255, message = "关键词长度不能超过255")
    private String keyword;
}

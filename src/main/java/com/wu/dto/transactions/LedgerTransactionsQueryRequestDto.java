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
@Schema(description = "収支記録ページ検索リクエスト。中文：流水分页查询请求")
public class LedgerTransactionsQueryRequestDto {

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "ページ番号。1から開始します。中文：页码，从1开始", example = "1")
    @Min(value = 1, message = "pageNum必须大于0")
    private Integer pageNum = 1;

    @Schema(description = "1ページあたりの件数。中文：每页条数", example = "10")
    @Min(value = 1, message = "pageSize必须大于0")
    private Integer pageSize = 10;

    @Schema(description = "開始日。中文：开始日期", example = "2026-05-01")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDate;

    @Schema(description = "終了日。中文：结束日期", example = "2026-05-31")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate endDate;

    @Schema(description = "記録種別：INCOME または EXPENSE。中文：流水类型", example = "EXPENSE")
    @Pattern(regexp = "INCOME|EXPENSE", message = "流水类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Schema(description = "口座ID。中文：账户ID", example = "1")
    private Long accountId;

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    private Long categoryId;

    @Schema(description = "メモ検索キーワード。description をあいまい検索します。中文：备注关键词，用于模糊搜索 description", example = "昼食")
    @Size(max = 255, message = "关键词长度不能超过255")
    private String keyword;
}

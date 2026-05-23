package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "カテゴリレスポンス。中文：分类响应")
public class CategoriesVo {

    @Schema(description = "カテゴリID。中文：分类ID", example = "3")
    private Long id;

    @Schema(description = "ユーザーID。中文：用户ID", example = "1")
    private Long userId;

    @Schema(description = "カテゴリ名。中文：分类名称", example = "昼食")
    private String name;

    @Schema(description = "カテゴリ種別：INCOME または EXPENSE。中文：分类类型", example = "EXPENSE")
    private String type;

    @Schema(description = "アイコン識別子。中文：图标标识", example = "food")
    private String icon;

    @Schema(description = "表示順。中文：排序值", example = "100")
    private Integer sortOrder;

    @Schema(description = "メモ。中文：备注", example = "平日の昼食支出")
    private String remark;

    @Schema(description = "作成日時。中文：创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新日時。中文：更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

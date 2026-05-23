package com.wu.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@Schema(description = "分类响应")
public class CategoriesVo {

    @Schema(description = "分类ID", example = "3")
    private Long id;

    @Schema(description = "用户ID", example = "1")
    private Long userId;

    @Schema(description = "分类名称", example = "午餐")
    private String name;

    @Schema(description = "分类类型：INCOME 或 EXPENSE", example = "EXPENSE")
    private String type;

    @Schema(description = "图标标识", example = "food")
    private String icon;

    @Schema(description = "排序值", example = "100")
    private Integer sortOrder;

    @Schema(description = "备注", example = "工作日午餐支出")
    private String remark;

    @Schema(description = "创建时间", example = "2026-05-23T10:00:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2026-05-23T10:00:00")
    private LocalDateTime updateTime;
}

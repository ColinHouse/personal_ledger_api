package com.wu.dto.categories;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@Schema(description = "新增分类请求")
public class CategoriesCreateRequestDto {

    @Schema(description = "用户ID", example = "1")
    @NotNull(message = "userId不能为空")
    private Long userId;

    @Schema(description = "分类名称", example = "午餐")
    @NotBlank(message = "分类名称不能为空")
    @Size(max = 128, message = "分类名称长度不能超过128")
    private String name;

    @Schema(description = "分类类型：INCOME 或 EXPENSE", example = "EXPENSE")
    @NotBlank(message = "分类类型不能为空")
    @Pattern(regexp = "INCOME|EXPENSE", message = "分类类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Schema(description = "图标标识", example = "food")
    @Size(max = 64, message = "图标长度不能超过64")
    private String icon;

    @Schema(description = "排序值，数字越小越靠前", example = "100")
    private Integer sortOrder;

    @Schema(description = "备注", example = "工作日午餐支出")
    @Size(max = 255, message = "备注长度不能超过255")
    private String remark;
}

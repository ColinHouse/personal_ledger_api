package com.wu.dto.categories;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoriesCreateRequestDto {

    @NotNull(message = "userId不能为空")
    private Long userId;

    @NotBlank(message = "分类名称不能为空")
    @Size(max = 128, message = "分类名称长度不能超过128")
    private String name;

    @NotBlank(message = "分类类型不能为空")
    @Pattern(regexp = "INCOME|EXPENSE", message = "分类类型只能是 INCOME 或 EXPENSE")
    private String type;

    @Size(max = 64, message = "图标长度不能超过64")
    private String icon;

    private Integer sortOrder;

    @Size(max = 255, message = "备注长度不能超过255")
    private String remark;
}

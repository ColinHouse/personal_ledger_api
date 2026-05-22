package com.wu.dto.categories;

import lombok.Data;

@Data
public class CategoriesCreateRequestDto {

    private Long userId;

    private String name;

    private String type;

    private String icon;

    private Integer sortOrder;

    private String remark;
}

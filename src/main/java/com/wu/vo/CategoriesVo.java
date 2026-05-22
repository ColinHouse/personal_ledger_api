package com.wu.vo;

import java.time.LocalDateTime;
import lombok.Data;

@Data
public class CategoriesVo {

    private Long id;

    private Long userId;

    private String name;

    private String type;

    private String icon;

    private Integer sortOrder;

    private String remark;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}

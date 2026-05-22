package com.wu.util;

import lombok.Getter;

@Getter
public enum ErrorEnum {
    SUCCESS(200, "success"),
    PARAM_ERROR(400, "参数错误"),
    VALIDATE_FAILED(400, "参数错误"),
    UNAUTHORIZED(401, "未登录"),
    FORBIDDEN(403, "无权限"),
    NOT_FOUND(404, "数据不存在"),
    BUSINESS_ERROR(50001, "业务异常"),
    SYSTEM_ERROR(500, "系统错误"),
    ERROR(500, "系统错误");

    private final Integer code;
    private final String message;

    ErrorEnum(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public String getMsg() {
        return message;
    }
}

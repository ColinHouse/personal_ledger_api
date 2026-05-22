package com.wu.util;

import lombok.Getter;

@Getter
public enum ErrorEnum {
    SUCCESS(200, "操作成功"),
    ERROR(500, "系统内部异常"),
    UNAUTHORIZED(401, "暂未登录..."),
    FORBIDDEN(403, "没有相关权限"),
    VALIDATE_FAILED(400, "参数检验失败");

    private final Integer code;
    private final String msg;

    private ErrorEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}

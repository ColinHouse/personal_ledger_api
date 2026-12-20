package com.wu.util;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorEnum {
    SUCCESS(200, "success", HttpStatus.OK),
    PARAM_ERROR(400, "参数错误", HttpStatus.BAD_REQUEST),
    VALIDATE_FAILED(400, "参数错误", HttpStatus.BAD_REQUEST),
    UNAUTHORIZED(401, "未登录", HttpStatus.UNAUTHORIZED),
    FORBIDDEN(403, "无权限", HttpStatus.FORBIDDEN),
    NOT_FOUND(404, "数据不存在", HttpStatus.NOT_FOUND),
    // 例如重名、还有流水不能删除：请求本身没错，但和现有数据冲突
    BUSINESS_ERROR(50001, "业务异常", HttpStatus.CONFLICT),
    SYSTEM_ERROR(500, "系统错误", HttpStatus.INTERNAL_SERVER_ERROR),
    ERROR(500, "系统错误", HttpStatus.INTERNAL_SERVER_ERROR);

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;

    ErrorEnum(Integer code, String message, HttpStatus httpStatus) {
        this.code = code;
        this.message = message;
        this.httpStatus = httpStatus;
    }

    public String getMsg() {
        return message;
    }
}

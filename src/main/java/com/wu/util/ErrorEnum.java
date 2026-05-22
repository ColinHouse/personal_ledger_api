package com.wu.util;

import lombok.Getter;

@Getter
public class ErrorEnum {
    // 等同于枚举里的 SUCCESS(200, "操作成功")
    public static final ErrorEnum SUCCESS = new ErrorEnum(200, "操作成功");
    public static final ErrorEnum ERROR = new ErrorEnum(500, "系统内部异常");
    public static final ErrorEnum UNAUTHORIZED = new ErrorEnum(401, "暂未登录...");
    public static final ErrorEnum FORBIDDEN = new ErrorEnum(403, "没有相关权限");
    public static final ErrorEnum VALIDATE_FAILED = new ErrorEnum(404, "参数检验失败");

    // 2. 成员变量
    private final Integer code;
    private final String msg;

    // 3. 私有化构造器（关键！防止别人 new 新对象）
    private ErrorEnum(Integer code, String msg) {
        this.code = code;
        this.msg = msg;
    }
}
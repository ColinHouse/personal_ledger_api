package com.wu.exception;

import com.wu.util.ErrorEnum;
import lombok.Getter;

@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;
    private final String message;

    public BusinessException(ErrorEnum errorEnum) {
        this(errorEnum.getCode(), errorEnum.getMessage());
    }

    public BusinessException(ErrorEnum errorEnum, String message) {
        this(errorEnum.getCode(), message);
    }

    public BusinessException(Integer code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }
}

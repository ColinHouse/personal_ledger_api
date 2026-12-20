package com.wu.exception;

import com.wu.util.ErrorEnum;
import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class BusinessException extends RuntimeException {

    private final Integer code;
    private final String message;
    private final HttpStatus httpStatus;

    public BusinessException(ErrorEnum errorEnum) {
        this(errorEnum, errorEnum.getMessage());
    }

    public BusinessException(ErrorEnum errorEnum, String message) {
        super(message);
        this.code = errorEnum.getCode();
        this.message = message;
        this.httpStatus = errorEnum.getHttpStatus();
    }
}

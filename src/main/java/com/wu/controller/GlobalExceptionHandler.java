package com.wu.controller;

import com.wu.util.AjaxResult;
import com.wu.util.ErrorEnum;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        return AjaxResult.error(ErrorEnum.VALIDATE_FAILED, e.getMessage());
    }
}

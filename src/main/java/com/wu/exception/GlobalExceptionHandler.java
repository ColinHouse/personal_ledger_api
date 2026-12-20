package com.wu.exception;

import com.wu.util.AjaxResult;
import com.wu.util.ErrorEnum;
import jakarta.validation.ConstraintViolationException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpMediaTypeNotSupportedException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // HTTP status 由错误码决定，例如 NOT_FOUND 返回 404，BUSINESS_ERROR 返回 409
    @ExceptionHandler(BusinessException.class)
    public ResponseEntity<AjaxResult<Void>> handleBusinessException(BusinessException e) {
        return ResponseEntity.status(e.getHttpStatus()).body(AjaxResult.error(e.getCode(), e.getMessage()));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleIllegalArgumentException(IllegalArgumentException e) {
        return AjaxResult.error(ErrorEnum.PARAM_ERROR, e.getMessage());
    }

    // @RequestBody 校验失败抛的 MethodArgumentNotValidException 是 BindException 的子类，这里一起处理
    @ExceptionHandler(BindException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleBindException(BindException e) {
        FieldError error = e.getFieldError();
        if (error == null) {
            return AjaxResult.error(ErrorEnum.PARAM_ERROR);
        }
        // 类型转换失败时（例如日期格式不对），默认信息里带 Java 类名，不能直接返回
        String message = error.isBindingFailure() ? error.getField() + "格式错误" : error.getDefaultMessage();
        return AjaxResult.error(ErrorEnum.PARAM_ERROR, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleConstraintViolationException(ConstraintViolationException e) {
        String message = e.getConstraintViolations().isEmpty()
                ? ErrorEnum.PARAM_ERROR.getMessage()
                : e.getConstraintViolations().iterator().next().getMessage();
        return AjaxResult.error(ErrorEnum.PARAM_ERROR, message);
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleMissingServletRequestParameterException(MissingServletRequestParameterException e) {
        return AjaxResult.error(ErrorEnum.PARAM_ERROR, e.getParameterName() + "不能为空");
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleMethodArgumentTypeMismatchException(MethodArgumentTypeMismatchException e) {
        return AjaxResult.error(ErrorEnum.PARAM_ERROR, e.getName() + "参数类型错误");
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public AjaxResult<Void> handleHttpMessageNotReadableException(HttpMessageNotReadableException e) {
        return AjaxResult.error(ErrorEnum.PARAM_ERROR, "JSON格式错误");
    }

    // 下面三个是 Spring 自己抛的异常。不单独处理就会落到最后的兜底方法，变成 500
    @ExceptionHandler(NoResourceFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public AjaxResult<Void> handleNoResourceFoundException(NoResourceFoundException e) {
        return AjaxResult.error(ErrorEnum.NOT_FOUND, "接口不存在");
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    @ResponseStatus(HttpStatus.METHOD_NOT_ALLOWED)
    public AjaxResult<Void> handleHttpRequestMethodNotSupportedException(HttpRequestMethodNotSupportedException e) {
        return AjaxResult.error(405, "不支持" + e.getMethod() + "请求");
    }

    @ExceptionHandler(HttpMediaTypeNotSupportedException.class)
    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    public AjaxResult<Void> handleHttpMediaTypeNotSupportedException(HttpMediaTypeNotSupportedException e) {
        return AjaxResult.error(415, "Content-Type必须是application/json");
    }

    // 两个请求同时通过了「是否重复」的检查时，后写入的会被数据库的唯一索引拦住
    @ExceptionHandler(DuplicateKeyException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public AjaxResult<Void> handleDuplicateKeyException(DuplicateKeyException e) {
        return AjaxResult.error(ErrorEnum.BUSINESS_ERROR, "数据已存在");
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public AjaxResult<Void> handleException(Exception e) {
        log.error("Request failed", e);
        return AjaxResult.error(ErrorEnum.SYSTEM_ERROR);
    }
}

package com.yahabibi.common;

import jakarta.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BizException.class)
    public Result<Void> handleBizException(BizException ex) {
        return Result.failed(ex.getErrorCode(), ex.getMessage());
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        BindException.class
    })
    public Result<Void> handleBindException(Exception ex) {
        String message = ErrorCode.BAD_REQUEST.getMessage();
        if (ex instanceof MethodArgumentNotValidException validException
            && validException.getBindingResult().hasFieldErrors()) {
            message = validException.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        } else if (ex instanceof BindException bindException
            && bindException.getBindingResult().hasFieldErrors()) {
            message = bindException.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        }
        return Result.failed(ErrorCode.BAD_REQUEST, message);
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public Result<Void> handleConstraintViolationException(ConstraintViolationException ex) {
        return Result.failed(ErrorCode.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler({
        IllegalArgumentException.class,
        HttpMessageNotReadableException.class
    })
    public Result<Void> handleBadRequest(Exception ex) {
        return Result.failed(ErrorCode.BAD_REQUEST, ex.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public Result<Void> handleException(Exception ex) {
        log.error("Unexpected server error", ex);
        return Result.failed(ErrorCode.INTERNAL_ERROR);
    }
}

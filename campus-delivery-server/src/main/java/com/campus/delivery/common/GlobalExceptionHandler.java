package com.campus.delivery.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import javax.servlet.http.HttpServletRequest;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public R<String> handleBusinessException(BusinessException e, HttpServletRequest request) {
        return R.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(UnauthorizedException.class)
    public R<String> handleUnauthorizedException(UnauthorizedException e, HttpServletRequest request) {
        return R.error(401, "未授权: " + e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public R<String> handleException(Exception e, HttpServletRequest request) {
        e.printStackTrace();
        return R.error("系统异常: " + e.getMessage());
    }
}

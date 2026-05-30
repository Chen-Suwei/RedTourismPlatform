package com.example.exception;

/**
 * 业务异常，用于向前端返回友好的错误提示
 */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) {
        super(message);
    }
}
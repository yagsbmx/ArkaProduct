package com.example.arkaproductapplication.application.common;

public record ServiceResult<T>(boolean success, String message, T data) {

    public static <T> ServiceResult<T> success(T data) {
        return new ServiceResult<>(true, null, data);
    }

    public static <T> ServiceResult<T> success(String message, T data) {
        return new ServiceResult<>(true, message, data);
    }

    public static <T> ServiceResult<T> failure(String message) {
        return new ServiceResult<>(false, message, null);
    }

    public static ServiceResult<Void> ok(String message) {
        return new ServiceResult<>(true, message, null);
    }
}

package com.example.campuserrand.dto.response;

import lombok.Data;

@Data
public class ApiResponse<T> {
    private Integer code;
    private String msg;
    private T data;

    private ApiResponse(Integer code, String msg, T data) {
        this.code = code;
        this.msg = msg;
        this.data = data;
    }

    public static <T> ApiResponse<T> success(String msg, T data) {
        return new ApiResponse<>(2000, msg, data);
    }

    public static <T> ApiResponse<T> success(T data) {
        return new ApiResponse<>(2000, "操作成功", data);
    }

    public static <T> ApiResponse<T> success(String msg) {
        return new ApiResponse<>(2000, msg, null);
    }

    public static <T> ApiResponse<T> error(String msg) {
        return new ApiResponse<>(5000, msg, null);
    }

    public static <T> ApiResponse<T> error(Integer code, String msg) {
        return new ApiResponse<>(code, msg, null);
    }
}
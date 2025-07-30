package com.springboot.blog.util;

import com.springboot.blog.dto.ApiResponse;

public class ApiResponseUtil {

    public static ApiResponse success(String message, Object data) {
        return ApiResponse.builder().statusCode(CustomResponseStatusCode.SUCCESS)
                .message(message).data(data).build();
    }

    public static ApiResponse success(String message) {
        return success(message, null);
    }

    public static ApiResponse failure(int statusCode, String message) {
        return ApiResponse.builder().statusCode(statusCode)
                .message(message).data(null).build();
    }

    public static ApiResponse error(String message) {
        return failure(CustomResponseStatusCode.INTERNAL_SERVER_ERROR, message);
    }

    public static ApiResponse notFound(String message) {
        return failure(CustomResponseStatusCode.NOT_FOUND, message);
    }

    public static ApiResponse badRequest(String message) {
        return failure(CustomResponseStatusCode.BAD_REQUEST, message);
    }

    public static ApiResponse unauthorized(String message) {
        return failure(CustomResponseStatusCode.UNAUTHORIZED, message);
    }

    public static ApiResponse conflict(String message) {
        return failure(CustomResponseStatusCode.ALREADY_EXISTS, message);
    }

    public static ApiResponse created(String message, Object data) {
        return ApiResponse.builder().statusCode(CustomResponseStatusCode.CREATED)
                .message(message).data(data).build();
    }
}

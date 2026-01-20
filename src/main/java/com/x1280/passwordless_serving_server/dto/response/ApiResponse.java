package com.x1280.passwordless_serving_server.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {
    private boolean result;
    private String msg;
    private String code;
    private T data;

    public static <T> ApiResponse<T> error(String message) {
        return ApiResponse.<T>builder()
                .result(false)
                .code(null)
                .data(null)
                .msg(message)
                .build();
    }
}

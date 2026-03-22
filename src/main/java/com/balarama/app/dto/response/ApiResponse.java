package com.balarama.app.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {
    private int code;
    private String message;
    private String errorCode;
    private String uiDisplayTitle;
    private String uiDisplayMessage;
    private T payload;

    public static <T> ApiResponse<T> success(T payload) {
        return ApiResponse.<T>builder()
                .code(1)
                .message("Success")
                .errorCode(null)
                .uiDisplayTitle("Success")
                .uiDisplayMessage("Success")
                .payload(payload)
                .build();
    }

    public static <T> ApiResponse<T> error(String message, String errorCode, T payload) {
        return ApiResponse.<T>builder()
                .code(0)
                .message(message)
                .errorCode(errorCode)
                .uiDisplayTitle("Error")
                .uiDisplayMessage(message)
                .payload(payload)
                .build();
    }
}
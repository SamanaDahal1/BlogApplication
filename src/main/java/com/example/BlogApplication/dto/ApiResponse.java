package com.example.BlogApplication.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean status;
    private String message;
    private T data;

    public static<T> ApiResponse<T> success(String message, T data) {
        return new ApiResponse<T>(true,message,data);
    }
    public static<T> ApiResponse<T> error(String message,T data){
       return new ApiResponse<>(false,message,null);
    }
    public static ApiResponse<Void> error(String message) {
        return new ApiResponse<>(false, message, null);
    }
}

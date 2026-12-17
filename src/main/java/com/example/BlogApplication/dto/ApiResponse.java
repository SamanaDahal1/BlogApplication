package com.example.BlogApplication.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponse<T> {
    private boolean status;
    private int statusCode;
    private String message;
    private T data;

    public static<T> ApiResponse<T> success(String message,int statusCode, T data) {
        return new ApiResponse<T>(true,statusCode,message,data);
    }
    public static<T> ApiResponse<T> error(String message,int statusCode,T data){
       return new ApiResponse<>(false,statusCode,message,null);
    }
    public static ApiResponse<Void> error(String message,int statusCode) {
        return new ApiResponse<>(false,statusCode, message, null);
    }
}

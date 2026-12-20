package com.agrisense.web;
import org.springframework.http.HttpStatus;
public class ApiException extends RuntimeException {
    public final HttpStatus status;
    public ApiException(HttpStatus status,String message){super(message);this.status=status;}
    public static ApiException notFound(String message){return new ApiException(HttpStatus.NOT_FOUND,message);}
    public static ApiException bad(String message){return new ApiException(HttpStatus.BAD_REQUEST,message);}
    public static ApiException forbidden(){return new ApiException(HttpStatus.FORBIDDEN,"This record is outside the selected demo user's access.");}
}

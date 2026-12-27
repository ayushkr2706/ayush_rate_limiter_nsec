package com.ayush.rateLimiterApp.tenantManagement.exception;

public class UserNotFoundException extends RuntimeException{

    public UserNotFoundException(String message){
        super(message);
    }
}

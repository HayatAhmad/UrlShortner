package com.example.url_shortener.exception;

public class InvalidUrlUpdateException extends RuntimeException{

    public InvalidUrlUpdateException(String message){
        super(message);
    }
}
